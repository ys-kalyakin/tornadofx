# Асинхронность

Долгие операции не должны выполняться в потоке JavaFX Application. TornadoFX
даёт небольшие хелперы, которые держат UI отзывчивым и автоматически
возвращают результат в UI-поток.

## runAsync / ui

`runAsync` выполняет блок в фоновом потоке; `ui` получает результат уже в
UI-потоке:

```kotlin
runAsync {
    controller.loadCustomers()          // фоновый поток
} ui {
    customerTable.items = it            // UI-поток
}
```

`runLater` планирует блок в UI-потоке (опционально с задержкой):

```kotlin
runLater(1.seconds) {
    statusLabel.text = "Done"
}
```

## Прогресс

Привяжите `TaskStatus` к индикатору прогресса и передайте его в `runAsync`:

```kotlin
class MyView : View() {
    val status = TaskStatus()

    override val root = vbox {
        progressbar(status.progress)
    }

    init {
        runAsync(status) {
            downloadAll()
        } ui {
            updateList(it)
        }
    }
}
```

## asyncItems

`asyncItems` загружает элементы в list-контрол в фоновом потоке и
присваивает результат в UI-потоке — распространённая альтернатива явной паре
`runAsync/ui`:

```kotlin
customerTable.asyncItems { controller.loadCustomers() }
```

## Отмена и завершение

Асинхронные задачи возвращают `Task`; завершение цепочкой через
`success`/`fail`:

```kotlin
runAsync { heavyComputation() }
    .success { showResult(it) }
    .fail { showError(it) }
```

Фреймворк останавливает свои пулы рабочих потоков при завершении приложения —
управлять жизненным циклом экзекуторов в обычных приложениях не нужно. Для
своей очистки при выходе используйте `beforeShutdown { }`.

## Корутины

Тела задач — suspend-функции, поэтому асинхронная механика напрямую
интегрируется с `kotlinx.coroutines`. Поддержка корутин опциональна:
TornadoFX компилируется против `kotlinx-coroutines-core` и
`kotlinx-coroutines-javafx` со scope `provided` и никогда не тянет их
транзитивно — объявите их сами, если используете корутинное API:

```xml
<dependency>
    <groupId>org.jetbrains.kotlinx</groupId>
    <artifactId>kotlinx-coroutines-core</artifactId>
    <version>1.10.2</version>
</dependency>
<dependency>
    <groupId>org.jetbrains.kotlinx</groupId>
    <artifactId>kotlinx-coroutines-javafx</artifactId>
    <version>1.10.2</version>
</dependency>
```

Классические цепочки `runAsync { } ui { }` работают и без этих зависимостей
на classpath.

### Suspend-тела задач

Тела `runAsync` и `task` могут приостанавливаться: вызывайте другие suspend-
функции, переходите в UI-поток через `ui { }` (suspend-член задачи) и
отчитывайтесь о прогрессе через `updateProgress`/`updateMessage`:

```kotlin
runAsync(status) {
    updateMessage("Загружаю клиентов...")
    val customers = api.fetchCustomers()          // suspend-вызов
    ui { customerTable.items = customers.asObservable() }
    customers                                     // станет значением задачи
} ui {
    statusLabel.text = "Загружено клиентов: ${it.size}"
}
```

Внутри suspend-тела `ui { }` немедленно отправляет блок в JavaFX Application
Thread и возобновляет тело с результатом блока; если вызов происходит прямо
в UI-потоке, блок выполняется без перехода между потоками. Обратите внимание
на отличие от цепочки `... ui { }`: цепочка навешивает колбэк успеха на
задачу, а suspend-`ui { }` выполняет переход прямо сейчас.

### Ожидание задач

Любую TornadoFX-задачу — и любого воркера JavaFX `Task`/`Service` — можно
ожидать из корутины без блокировки потока. Ошибка задачи выбрасывается в
точке ожидания, а отменённая задача возобновляет ожидающую корутину с
`CancellationException`:

```kotlin
scope.launch {
    val customers = downloadTask.await()
    withContext(Dispatchers.JavaFx) { customerTable.items = customers }
}
```

### Маппинг отмены

Отмена работает в обоих направлениях:

- Отмена задачи отменяет выполняющееся тело: оно останавливается в ближайшей
  точке приостановки, а задача переходит в состояние cancelled.
- Отмена корутины, ожидающей запущенную задачу, отменяет эту задачу —
  фоновая работа не переживает ожидающую её корутину.
- `CancellationException`, вылетевший из тела, трактуется как отмена, а не
  как ошибка: задача переходит в состояние cancelled.

```kotlin
val download = runAsync(status) {
    updateMessage("Скачиваю...")
    api.download().await()
} ui { showResult(it) }

// Позже, откуда угодно:
download.cancel()   // тело остановится в ближайшей точке приостановки
```

## Scope, привязанный к lifecycle

У каждого `UIComponent` есть `lifecycleScope` — `CoroutineScope`, связанный
с жизненным циклом компонента. Scope использует `SupervisorJob` и
`Dispatchers.Default`; запускайте фоновую работу из него, а не создавайте
отдельный scope:

```kotlin
class CustomerView : View() {
    private val controller: CustomerController by inject()
    private val customers = FXCollections.observableArrayList<Customer>()

    override val root = tableview(customers) {
        column("Name", Customer::name)
    }

    init {
        controller.customerFlow.collectAsObservableList(lifecycleScope, customers)
    }
}
```

Scope отменяется при undock компонента, закрытии его окна или uninit. Вместе
с ним отменяются все дочерние корутины, поэтому вручную отслеживать и
отменять их не нужно. При повторном dock создаётся новый scope; ссылка на
старый отменённый scope остаётся отменённой.

Диспетчер по умолчанию — `Dispatchers.Default`, он подходит для CPU-работы.
Для блокирующих вызовов переключайтесь на `Dispatchers.IO`:

```kotlin
lifecycleScope.launch {
    val customers = withContext(Dispatchers.IO) { api.loadCustomersBlocking() }
    customerTable.items = customers.asObservable()
}
```

Ручная отмена scope также останавливает Flow-мосты ниже. Если после отмены
нужен новый scope, а компонент всё ещё docked, обратитесь к `lifecycleScope`
ещё раз.

## Мосты Flow и StateFlow

`collectAsObservableList` собирает `Flow` в переданном scope и добавляет
каждый элемент в JavaFX `ObservableList` в FX-потоке. Список возвращается
сразу, сбор идёт асинхронно:

```kotlin
val customers = FXCollections.observableArrayList<Customer>()
controller.customerFlow.collectAsObservableList(lifecycleScope, customers)
```

Каждая эмиссия добавляет один элемент. Если Flow отдаёт целые снимки,
сначала сделайте `map`, либо используйте собственный helper замены списка.
Отмена scope останавливает сбор; эмиссия, которая уже находится в полёте,
проверяется перед изменением списка.

`asProperty` представляет `StateFlow` как read-only JavaFX property. Свойство
сразу получает текущее значение StateFlow и следует за обновлениями в
FX-потоке:

```kotlin
class StatusView : View() {
    private val controller: StatusController by inject()
    private val status = controller.status.asProperty(lifecycleScope)

    override val root = vbox {
        label(status)
    }
}
```

Свойство намеренно read-only; меняйте `MutableStateFlow` во view model.
Оба моста относятся к опциональному корутинному API: потребителям, которые
используют только классические `runAsync`/`task`, kotlinx-coroutines в
runtime по-прежнему не нужен.
