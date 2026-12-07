# Лабораторна робота №1 - Доставлення посилок

**Розгортання Java-проєкту та базова обробка даних**

**Курс:** Кросплатформні засоби програмування
**Робота:** №1
**Варіант:** 15
**Предметна область:** доставлення посилок
**Мова:** Java 21
**Система збірки:** Maven

## Опис

Програма призначена для читання, перевірки та обробки списку записів про доставлення посилок.

Для кожного запису використовуються такі поля:

```text
id;weightKg;city;deliveryDays;express
```

де:

- `id` — ідентифікатор посилки;
- `weightKg` — вага посилки в кілограмах;
- `city` — місто доставлення;
- `deliveryDays` — термін доставлення в днях;
- `express` — ознака експрес-доставлення (`true` або `false`).

## Показники варіанта 15

Програма обчислює:

- кількість коректних записів;
- середню вагу (кг);
- найбільший термін доставлення (дн.);
- кількість експрес-доставлень.

## Формат вхідних даних

Вхідний файл містить один запис на рядок, без заголовка.

Роздільник полів:

```text
;
```

Кодування:

```text
UTF-8
```

| Поле | Тип | Приклад | Правила перевірки |
|------|-----|---------|-------------------|
| id | String | P001 | не порожнє |
| weightKg | double | 2.5 | число з крапкою, не від'ємне |
| city | String | Львів | не порожнє |
| deliveryDays | int | 3 | ціле число, не від'ємне |
| express | boolean | true | лише `true` або `false` |

Приклад:

```text
P001;2.5;Львів;2;true
P002;10.0;Київ;4;false
P003;0.8;Одеса;3;true
```

Некоректні рядки не враховуються у розрахунках. Для них програма виводить номер рядка та причину помилки.

Приклад вхідного файлу `data/input.csv` містить як коректні, так і некоректні записи.

## Запуск

### Через Maven Wrapper

На macOS/Linux:

```bash
./mvnw -B clean verify
```

На Windows:

```text
mvnw.cmd -B clean verify
```

### Запуск програми

Після компіляції:

```bash
java -cp target/classes ua.lpnu.kzp.Main
```

### Запуск із власним вхідним файлом

```bash
java -cp target/classes ua.lpnu.kzp.Main --input data/input.csv
```

### Запис звіту у файл

```bash
java -cp target/classes ua.lpnu.kzp.Main --input data/input.csv --output out/report.txt
```

За замовчуванням звіт записується у `out/report.txt` і виводиться в консоль.

### Довідка

```bash
java -cp target/classes ua.lpnu.kzp.Main --help
```

### Версія

```bash
java -cp target/classes ua.lpnu.kzp.Main --version
```

Поза JAR-файлом версія виводиться як `dev`.

## Запуск executable JAR

Після виконання:

```bash
./mvnw -B clean package
```

програму можна запустити командою:

```bash
java -jar target/lab01-1.0.0.jar --input data/input.csv
```

Довідка:

```bash
java -jar target/lab01-1.0.0.jar --help
```

Версія:

```bash
java -jar target/lab01-1.0.0.jar --version
```

## Тестування

Для запуску JUnit-тестів:

```bash
./mvnw -B test
```

Тести перевіряють:

- коректний запис і правильний розрахунок показників;
- середню вагу для кількох записів;
- порожній рядок;
- неправильну кількість полів;
- нечислове значення;
- від'ємне значення;
- значення NaN та Infinity у вазі (відхиляються як помилковий формат);
- порожній `id`;
- хибне значення `express`;
- ситуацію, коли всі записи некоректні (без ділення на нуль);
- українські символи;
- параметри командного рядка (`--help`, `--version`, `--input`, `--output`);
- параметр без значення та невідомий параметр;
- відсутній вхідний файл;
- створення файлу звіту.

Поточна тестова конфігурація містить 19 автоматичних тестів
(`ParcelReportTest` — 12, `MainTest` — 7).

## Статичний аналіз

SpotBugs запускається автоматично під час:

```bash
./mvnw -B verify
```

На етапі `verify` виконуються тести, створюється JAR та запускається статичний аналіз SpotBugs.

## GitHub Actions

CI налаштований для трьох операційних систем:

- Ubuntu;
- Windows;
- macOS.

Workflow використовує Java 21 та Maven Wrapper.

Для кожної операційної системи виконується:

```text
clean verify
```

У межах CI перевіряються:

- компіляція проєкту;
- JUnit-тести;
- SpotBugs;
- створення JAR.

Готовий JAR завантажується як GitHub Actions artifact.

## Версія та випуск

Версія програми задана в `pom.xml` (`<version>1.0.0</version>`) і записується в маніфест JAR-файлу.
Перевірка:

```bash
java -jar target/lab01-1.0.0.jar --version
```

Вивід:

```text
lab01 1.0.0
```

Випуск позначається Git-тегом `v1.0.0`. CI запускається і на тегах `v*` та перевіряє,
що тег збігається з версією в `pom.xml`. Готовий JAR доступний у GitHub Release
та як артефакт workflow.

## Робота через GitHub

- Завдання плануються як GitHub Issues.
- Кожна зміна виконується в окремій гілці й вливається в `main` через Pull Request.
- Дефекти пов'язуються з виправленнями через `Closes #N` в описі Pull Request.

## Структура проєкту

```text
.
├── .github/
│   ├── ISSUE_TEMPLATE/
│   │   └── bug_report.md
│   ├── workflows/
│   │   └── ci.yml
│   └── pull_request_template.md
├── .mvn/
│   └── wrapper/
│── ai/
│   ├── devops.md
│   ├── manager.md   
├── data/
│   └── input.csv
├── src/
│   ├── main/
│   │   └── java/
│   │       └── ua/lpnu/kzp/
│   │           ├── FileReport.java
│   │           ├── Main.java
│   │           └── ParcelReport.java
│   └── test/
│       └── java/
│           └── ua/lpnu/kzp/
│               ├── MainTest.java
│               └── ParcelReportTest.java
├── .editorconfig
├── .gitattributes
├── .gitignore
├── pom.xml
├── README.md
├── REPORT.md
├── mvnw
└── mvnw.cmd
```

Призначення класів:

- `Main` — розбір аргументів командного рядка і запуск;
- `FileReport` — читання та запис файлів (UTF-8, `Path`);
- `ParcelReport` — перевірка записів, обчислення показників, формування тексту звіту.

## Параметри командного рядка

Програма підтримує такі параметри:

| Параметр | Призначення |
|----------|-------------|
| `--help` | показати довідку |
| `--version` | показати версію програми |
| `--input FILE` | вказати шлях до вхідного CSV-файлу |
| `--output FILE` | вказати шлях до файлу звіту |

За замовчуванням вхідні дані читаються з:

```text
data/input.csv
```

Якщо параметр `--input` або `--output` указано без значення, або параметр невідомий, програма виводить повідомлення про помилку і завершується.

## Приклад результату

Для поточного `data/input.csv` програма отримує:

```text
Коректних записів: 3
Середня вага: 4.43 кг
Найбільший термін: 4 дн.
Експрес-доставлень: 2
Помилок: 5
Рядок 4: числове поле має помилковий формат
Рядок 5: від'ємне числове значення
Рядок 6: порожній id або місто
Рядок 7: очікується 5 полів, отримано 3
Рядок 8: express має бути true або false
```

Перевірка середньої ваги: (2.5 + 10.0 + 0.8) / 3 ≈ 4.43.

## Версія

Поточна версія програми:

```text
1.0.0
```

# Лабораторна робота №2

**Рефакторинг Java-проєкту та перехід до об'єктної моделі**

**Курс:** Кросплатформні засоби програмування  
**Робота:** №2  
**Варіант:** 15  
**Предметна область:** доставлення посилок  
**Мова:** Java 21  
**Система збірки:** Maven  
**Поточна версія:** `2.0.0`

## Опис

У лабораторній роботі №2 виконано перехід від рядкового представлення даних до об'єктної моделі.

Основна мета — покращити структуру програми, забезпечити інкапсуляцію даних, перенести валідацію до класу-сутності та додати автоматизовані тести.

Під час рефакторингу:

- створено клас-сутність `Parcel`;
- реалізовано фабричний метод `fromCsv()`;
- додано допоміжний `record WeightDelivery`;
- реалізовано незмінність об'єктів;
- додано шаблон проєктування Builder;
- розширено автоматизоване тестування.

**Формат вхідного CSV-файлу та результати роботи програми залишилися сумісними з лабораторною роботою №1.**

## Основні класи

### Parcel

`Parcel` — основний клас-сутність, який представляє одну посилку.

Клас містить такі поля:

```java
private final String id;
private final double weightKg;
private final String city;
private final int deliveryDays;
private final boolean express;
```

**Особливості реалізації:**

- клас оголошено `final`;
- усі поля мають модифікатори `private final`;
- setter-и відсутні;
- валідація виконується в конструкторі;
- значення `NaN`, `Infinity` і `-Infinity` не допускаються;
- для перевірки ваги використовується `Double.isFinite()`.

**Правила коректності даних:**

- `id` — ідентифікатор посилки, не може бути `null` або порожнім;
- `weightKg` — вага посилки, скінченне число не менше 0;
- `city` — місто доставлення, не може бути `null` або порожнім;
- `deliveryDays` — термін доставлення, не менше 0;
- `express` — ознака експрес-доставлення (`true` або `false`).

### Створення об'єкта з CSV

Для перетворення CSV-рядка на об'єкт використовується статичний фабричний метод:

```java
Parcel.fromCsv(String line)
```

**Формат CSV:**

```text
id;weightKg;city;deliveryDays;express
```

Метод `fromCsv()` перевіряє структуру рядка, перетворює текстові значення на відповідні типи та створює об'єкт `Parcel`.

Якщо дані некоректні, запис не додається до списку посилок.

### WeightDelivery

`WeightDelivery` — допоміжний незмінний тип даних, реалізований за допомогою `record`.

```java
record WeightDelivery(double weightKg, int deliveryDays)
```

Record містить:

- `weightKg` — вагу посилки;
- `deliveryDays` — термін доставлення.

Для отримання цих значень із класу `Parcel` використовується метод:

```java
Parcel.toWeightDelivery()
```

`WeightDelivery` використовується під час обчислення середньої ваги та найбільшого терміну доставлення.

## Порівняння Lab 1 і Lab 2

| Характеристика | Lab 1 | Lab 2 |
|---|---|---|
| Представлення запису | Рядок та окремі змінні | `Parcel` |
| Розбір CSV | `ParcelReport.buildReport()` | `Parcel.fromCsv()` |
| Валідація | У циклі обробки | У конструкторі |
| Зберігання даних | Окремі значення | `List<Parcel>` |
| Допоміжні значення | Окремі змінні | `WeightDelivery` |
| Перевірка NaN / Infinity | Обробка помилкового числового формату | `Double.isFinite()` |
| Створення об'єкта | Без окремого класу-сутності | Конструктор + Builder |
| Кількість тестів | 19 | 50 |
| Версія | `1.0.0` | `2.0.0` |
| JAR | `lab01-1.0.0.jar` | `lab01-2.0.0.jar` |

## Результати виконання

Для перевірки використано контрольний файл:

```text
data/input.csv
```

**Результат роботи програми:**

```text
Коректних записів: 3
Середня вага: 4.43 кг
Найбільший термін: 4 дн.
Експрес-доставлень: 2
Помилок: 5
```

**Показники варіанта №15:**

Програма обчислює:

- кількість коректних записів;
- середню вагу посилок (кг);
- найбільший термін доставлення (дні);
- кількість експрес-доставлень.

Результати Lab 1 і Lab 2 однакові. Отже, після рефакторингу зовнішня поведінка програми залишилася незмінною.

## Тестування

Для автоматизованого тестування використовується **JUnit 5**.

**Команда запуску тестів:**

```powershell
.\mvnw.cmd test
```

**Результат виконання:**

```text
Tests run: 50, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

### Розподіл тестів

| Тестовий клас | Кількість тестів |
|---|---:|
| `MainTest` | 7 |
| `ParcelReportTest` | 12 |
| `ParcelTest` | 15 |
| `ParcelEngineeringTest` | 8 |
| `ParcelBuilderTest` | 8 |
| **Разом** | **50** |

**Перевіряються такі випадки:**

- коректні та граничні значення;
- `null` і порожні рядки;
- від'ємна вага;
- від'ємний термін доставлення;
- `NaN`;
- `Infinity`;
- `-Infinity`;
- правильність роботи `fromCsv()`;
- неправильна кількість полів CSV;
- неправильний числовий формат;
- робота `WeightDelivery`;
- коди завершення програми;
- створення об'єктів через Builder;
- неможливість обходу валідації через Builder.

Попередні 19 тестів лабораторної роботи №1 продовжують успішно проходити.

## Maven і SpotBugs

Для керування залежностями та збіркою використовується Maven.

**Команда повної перевірки:**

```powershell
.\mvnw.cmd clean verify
```

**Результат:**

```text
BugInstance size is 0
Error size is 0
No errors/warnings found
BUILD SUCCESS
```

Статичний аналіз SpotBugs не виявив дефектів.

## Незмінність і Builder ⭐

Клас `Parcel` реалізовано як повністю незмінний.

**Основні характеристики:**

- клас `final`;
- поля `private final`;
- setter-и відсутні;
- перевірка значень виконується під час створення об'єкта.

Для зручного створення об'єктів реалізовано:

```java
Parcel.Builder
```

**Приклад використання Builder:**

```java
Parcel parcel = Parcel.builder()
        .id("P001")
        .weightKg(2.5)
        .city("Львів")
        .deliveryDays(2)
        .express(true)
        .build();
```

Метод `build()` викликає основний конструктор `Parcel`, тому Builder не дозволяє обійти перевірку інваріантів.

**Для Builder реалізовано 8 тестів.**

Перевіряються:

- коректне створення об'єкта;
- відхилення некоректної ваги;
- відхилення від'ємного терміну доставлення;
- відхилення відсутніх обов'язкових полів;
- збереження правил валідації конструктора.

## JAR

Після успішної збірки створюється виконуваний JAR-файл.

**Поточний JAR:**

```text
target/lab01-2.0.0.jar
```

**Перевірка версії:**

```powershell
java -jar target\lab01-2.0.0.jar --version
```

**Результат:**

```text
lab01 2.0.0
```

**Запуск програми:**

```powershell
java -jar target\lab01-2.0.0.jar --input data\input.csv --output out\report.txt
```

Програма читає CSV-файл, перевіряє записи, обчислює статистику та формує текстовий звіт.

## GitHub Actions

Для автоматизації перевірок використовується GitHub Actions.

**CI запускається на трьох операційних системах:**

| Операційна система | Результат |
|---|---|
| Ubuntu | Success |
| Windows | Success |
| macOS | Success |

**Під час виконання workflow:**

- запускається Maven `verify`;
- виконуються автоматизовані тести;
- запускається SpotBugs;
- перевіряється версія програми;
- JAR публікується як artifact.

**Успішний workflow:**

https://github.com/igorok-1715/kzplab01-mishchenko/actions/runs/43726664989

У результаті опубліковано **3 JAR artifacts**.

## GitHub Issues

Для організації роботи використано GitHub Issues.

| Issue | Виконана робота |
|---|---|
| `#23` | Створення `Parcel` і методу `fromCsv()` |
| `#24` | Реалізація `WeightDelivery` |
| `#25` | Тести `Parcel` і `WeightDelivery` |
| `#27` | Оновлення README і REPORT |
| `#30` | Реалізація `Parcel.Builder` і реліз `2.0.0` |

Усі зазначені Issues завершено та закрито.

## Pull Requests

Для внесення змін до проєкту використано Pull Requests.

| Pull Request | Виконана робота |
|---|---|
| `#28` | `Parcel`, `fromCsv()`, `WeightDelivery`, тести та документація |
| `#29` | Інженерний рівень і додаткові тести |
| `#31` | `Parcel.Builder` і реліз `2.0.0` |
| `#32` | Оновлення документації |

**Фінальний Pull Request основної реалізації:**

https://github.com/igorok-1715/kzplab01-mishchenko/pull/31

CI на Pull Request успішно пройшов на Ubuntu, Windows і macOS.

## Структура проєкту

**Основні файли лабораторної роботи №2:**

```text
src/
├── main/java/ua/lpnu/kzp/
│   ├── Main.java
│   ├── FileReport.java
│   ├── ParcelReport.java
│   ├── Parcel.java
│   └── WeightDelivery.java
└── test/java/ua/lpnu/kzp/
    ├── MainTest.java
    ├── ParcelReportTest.java
    ├── ParcelTest.java
    ├── ParcelEngineeringTest.java
    └── ParcelBuilderTest.java
```

## Підсумок

У лабораторній роботі №2:

- створено клас-сутність `Parcel`;
- реалізовано метод `fromCsv()`;
- додано `record WeightDelivery`;
- валідацію перенесено до предметної моделі;
- реалізовано перевірку скінченних чисел;
- забезпечено незмінність `Parcel`;
- реалізовано `Parcel.Builder`;
- Builder не обходить валідацію конструктора;
- кількість тестів збільшено з 19 до 50;
- SpotBugs не виявив дефектів;
- CI успішно працює на Ubuntu, Windows і macOS;
- версію оновлено до `2.0.0`;
- JAR публікується як artifact;
- результати лабораторних робіт №1 і №2 залишилися однаковими.

**Git-тег фінальної версії:**

```text
v2.0.0
```

**Посилання на реліз:**

https://github.com/igorok-1715/kzplab01-mishchenko/tree/v2.0.0

**Репозиторій проєкту:**

https://github.com/igorok-1715/kzplab01-mishchenko

# Лабораторна робота №3

Поточна версія: 3.0.0.

Варіант: №15  
Предметна область: доставлення посилок.

У Lab 3 модель розширено за допомогою успадкування, enum і поліморфізму.

## Основні зміни

Створено ієрархію:

```text
Parcel
├── RegularParcel
└── ExpressParcel
```

Parcel став абстрактним базовим класом і містить спільні поля та валідацію.

RegularParcel і ExpressParcel є різновидами Parcel (is-a), тому для них використано успадкування.

Підтипи мають власні правила:

- RegularParcel — вартість доставлення обчислюється за формулою `50.0 + weightKg * 10.0`, термін залишається незмінним;
- ExpressParcel — вартість доставлення обчислюється за формулою `100.0 + weightKg * 20.0`, термін скорочується на один день, але не нижче нуля.

Додано enum:

```java
DeliveryKind
```

зі значеннями:

```text
REGULAR
EXPRESS
```

## Поліморфізм

У базовому класі оголошено:

```java
public abstract DeliveryKind getDeliveryKind();
public abstract int calculateDeliveryTime();
public abstract double calculateDeliveryCost();
```

Підтипи мають різні реалізації цих методів.

Об'єкти зберігаються у:

```java
List<Parcel>
```

і обробляються через:

```java
parcel.calculateDeliveryTime();
parcel.calculateDeliveryCost();
```

без if або switch за конкретним підтипом.

## equals() і hashCode()

Реалізовано логічну рівність об'єктів через:

```java
equals()
hashCode()
```

Рівність перевірено за допомогою:

```java
HashSet<Parcel>
```

Рівні об'єкти не створюють дублікати у HashSet.

## Порівняння Lab 2 і Lab 3

| Характеристика | Lab 2 | Lab 3 |
|---|---|---|
| Базова модель | Один Parcel | Абстрактний Parcel |
| Типи посилок | Один клас | RegularParcel, ExpressParcel |
| Категорія | boolean express | DeliveryKind |
| Розрахунок вартості | Окремий метод відсутній | Поліморфний calculateDeliveryCost() |
| Розрахунок терміну | deliveryDays | calculateDeliveryTime() |
| Обробка | List<Parcel> | List<Parcel> з різними підтипами |
| Рівність | Стандартна Object | equals() + hashCode() |
| Перевірка колекції | Не використовувалась | HashSet |
| Кількість тестів | 50 | 79 |
| Версія | 2.0.0 | 3.0.0 |
| JAR | lab01-2.0.0.jar | lab01-3.0.0.jar |

## Сумісність із Lab 2

Формат CSV не змінено:

```text
id;weightKg;city;deliveryDays;express
```

Контрольний результат також залишився без змін:

```text
Кількість коректних записів: 3
Кількість некоректних записів: 5
Середня вага посилок: 4.43 кг
Найбільший термін доставлення: 4 дні
Кількість експрес-доставлень: 2
```

## Тестування

Запуск:

```powershell
.\mvnw.cmd test
```

Результат:

```text
Tests run: 79, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Повна перевірка:

```powershell
.\mvnw.cmd verify
```

SpotBugs:

```text
BugInstance size is 0
Error size is 0
BUILD SUCCESS
```

## JAR

Створення:

```powershell
.\mvnw.cmd package
```

Поточний JAR:

```text
target/lab01-3.0.0.jar
```

Перевірка версії:

```powershell
java -jar target\lab01-3.0.0.jar --version
```

Результат:

```text
lab01 3.0.0
```

## Додаткове завдання ⭐ — sealed-ієрархія

Базовий тип оголошено як sealed:

```java
public abstract sealed class Parcel
        permits RegularParcel, ExpressParcel
```

Тому безпосередніми підтипами можуть бути лише:

```text
RegularParcel
ExpressParcel
```

Обидва підтипи оголошено як final.

Для демонстрації вичерпної перевірки використано pattern matching у switch:

```java
return switch (parcel) {
    case RegularParcel regular -> "Звичайне доставлення";
    case ExpressParcel express -> "Експрес-доставлення";
};
```

Гілка default не потрібна, оскільки компілятор знає повний перелік дозволених підтипів.

Switch не дублює логіку calculateDeliveryTime() та calculateDeliveryCost(): він використовується лише для визначення конкретного типу посилки та повернення його текстового опису.

Для sealed-ієрархії додано окремі тести. Загальна кількість тестів — 79.

## Підсумок

У Lab 3:

- створено абстрактний Parcel;
- додано RegularParcel і ExpressParcel;
- додано DeliveryKind;
- реалізовано поліморфні calculateDeliveryTime() і calculateDeliveryCost();
- реалізовано equals() і hashCode();
- рівність перевірено через HashSet;
- реалізовано sealed-ієрархію та pattern matching switch;
- кількість тестів збільшено до 79;
- збережено результати попередньої роботи;
- версію оновлено до 3.0.0.

---

# Лабораторна робота №4

**Дисципліна:** Кросплатформні засоби програмування  
**Варіант:** №15  
**Предметна область:** Доставлення посилок  
**Java:** 21  
**Версія:** 4.0.0  
**Гілка:** lab4-level3

## Мета роботи

Реалізувати основні операції обробки поліморфної колекції `List<Parcel>` із використанням Java Stream API зі збереженням попередніх контрольних показників програми.

Предметну модель розширено полями габаритів та статусу доставлення.

Збережено підтримку попереднього формату вхідного запису:

```text
id;weightKg;city;deliveryDays;express
```

Додано підтримку розширеного формату CSV:

```text
id;weightKg;city;deliveryDays;express;dimensions;status
```

## Реалізовані Stream API запити

Для потокової обробки створено окремий клас `ParcelQueries`.

Реалізовано п'ять основних запитів та окремий Optional-пошук:

| Метод | Призначення |
|---|---|
| `filterInTransit()` | Відбір посилок зі статусом «у дорозі» |
| `mapCities()` | Перетворення посилок у список міст доставлення |
| `countByCity()` | Групування посилок за містом із визначенням їх кількості |
| `weightStatistics()` | Статистика ваги через `DoubleSummaryStatistics` |
| `topByWeight()` | Top-N за вагою та номером посилки |
| `findById()` | Пошук посилки за номером через `Optional` |

Усі запити працюють через спільний тип:

```java
List<Parcel>
```

Запити не містять `if` або `switch` за конкретним підтипом посилки.

## Основні запити

### Filter

```java
parcels.stream()
        .filter(p -> p.getStatus() == ParcelStatus.IN_TRANSIT)
        .toList();
```

До результату входять лише посилки зі статусом `IN_TRANSIT`.

### Map

```java
parcels.stream()
        .map(Parcel::getCity)
        .toList();
```

Результат:

```java
List<String>
```

### Grouping

```java
parcels.stream()
        .collect(Collectors.groupingBy(
                Parcel::getCity,
                Collectors.counting()
        ));
```

Результат:

```java
Map<String, Long>
```

### Statistics

```java
parcels.stream()
        .mapToDouble(Parcel::getWeightKg)
        .summaryStatistics();
```

Результат:

```java
DoubleSummaryStatistics
```

Обчислюються:

- `count` — кількість посилок;
- `sum` — сумарна вага;
- `min` — мінімальна вага;
- `max` — максимальна вага;
- `average` — середня вага.

Для порожньої колекції:

```text
count = 0
sum = 0.0
average = 0.0
min = Infinity
max = -Infinity
```

### Top-N

Компаратор:

```java
Comparator.comparingDouble(Parcel::getWeightKg)
        .reversed()
        .thenComparing(Parcel::getId)
```

Порядок:

- вага — за спаданням;
- при однаковій вазі номер посилки — за зростанням;
- після сортування застосовується `limit(n)`.

Перевірено:

- `n = 0`;
- `n = 1`;
- `n > size`;
- `n < 0` → `IllegalArgumentException`;
- однакові значення ваги;
- порожню колекцію.

### Optional

```java
parcels.stream()
        .filter(p -> p.getId().equals(id))
        .findFirst();
```

Результат:

```java
Optional<Parcel>
```

Якщо посилка відсутня:

```java
Optional.empty()
```

Якщо номер дублюється, `findFirst()` повертає перший запис у початковому порядку.

## Stream API у ParcelReport

У Lab 3 підсумкові значення обчислювалися вручну в циклі `for`.

У Lab 4 до класу `ParcelReport` інтегровано запити Stream API:

```java
List<Parcel> inTransit =
        ParcelQueries.filterInTransit(parcels);

List<String> cities =
        ParcelQueries.mapCities(parcels);

Map<String, Long> cityCounts =
        ParcelQueries.countByCity(parcels);

DoubleSummaryStatistics stats =
        ParcelQueries.weightStatistics(parcels);

List<Parcel> top5 =
        ParcelQueries.topByWeight(parcels, 5);

Optional<Parcel> foundParcel =
        ParcelQueries.findById(parcels, "P001");
```

Попередні контрольні показники залишено незмінними, а звіт доповнено результатами Stream API.

Цикл читання CSV залишено, оскільки він відповідає за нумерацію рядків та окрему обробку помилок.

## Контрольний набір Lab 4

Для перевірки Stream API використано:

```text
data/input.csv
```

Набір містить 8 записів, із яких 3 коректні та 5 помилкових.

Коректні записи:

| Номер | Вага, кг | Місто | Термін, дн. | Експрес | Статус |
|---|---:|---|---:|---|---|
| P001 | 2.5 | Львів | 2 | true | IN_TRANSIT |
| P002 | 10.0 | Київ | 4 | false | DELIVERED |
| P003 | 0.8 | Одеса | 3 | true | IN_TRANSIT |

Додатковими тестами перевірено:

- дублікати;
- порожні колекції;
- однакові значення ваги;
- граничні значення N;
- відсутній ключ для `Optional.empty()`.

**Filter:**

```text
Посилки у дорозі:
P001 — Львів
P003 — Одеса
```

**Map:**

```text
[Львів, Київ, Одеса]
```

**Grouping:**

```text
Одеса: 1
Львів: 1
Київ: 1
```

**Statistics:**

```text
count = 3
sum = 13.30
min = 0.80
max = 10.00
average = 4.43
```

**Top-5:**

```text
P002 — Київ — 10.00 кг
P001 — Львів — 2.50 кг
P003 — Одеса — 0.80 кг
```

Оскільки набір містить три коректні записи, top-5 повертає всі три посилки.

**Optional:**

```text
P001 -> Посилку знайдено: P001 — Львів
P999 -> Optional.empty()
```

## Додаткове завдання ⭐

Реалізовано дворівневе групування:

```java
Map<ParcelStatus, Map<String, Double>>
```

Через:

```java
Collectors.groupingBy(
        Parcel::getStatus,
        Collectors.groupingBy(
                Parcel::getCity,
                Collectors.summingDouble(Parcel::getWeightKg)
        )
);
```

Перший рівень — `ParcelStatus`, другий — місто доставлення.

Для кожної групи обчислюється сумарна вага посилок.

Результат:

```text
Дворівневе групування посилок:
Статус: IN_TRANSIT
  Одеса: 0.80 кг
  Львів: 2.50 кг
Статус: DELIVERED
  Київ: 10.00 кг
```

Також додано окремий тест, який перевіряє, що Stream-запити не змінюють вхідну колекцію.

## Еквівалентність Lab 3 і Lab 4

### Порівняння «Цикли → Stream API»

| Обчислення | Цикловий стиль | Stream API |
|---|---|---|
| Сумарна вага | Накопичення у циклі `for` | `DoubleSummaryStatistics.getSum()` |
| Середня вага | Сума / кількість | `DoubleSummaryStatistics.getAverage()` |
| Мінімальна вага | `Math.min()` | `DoubleSummaryStatistics.getMin()` |
| Максимальна вага | `Math.max()` | `DoubleSummaryStatistics.getMax()` |
| Фільтрація | `if` у циклі | `filter()` |
| Перетворення | Ручне формування списку | `map()` |
| Групування | Ручна робота з `Map` | `groupingBy()` |
| Top-N | Сортування й обрізання | `sorted()` + `limit()` |
| Пошук | Цикл / `null` | `findFirst()` + `Optional` |

Контрольні показники Lab 3 збережено:

| Показник | Lab 3 | Lab 4 |
|---|---:|---:|
| Кількість коректних записів | 3 | 3 |
| Середня вага | 4.43 кг | 4.43 кг |
| Найбільший термін | 4 дн. | 4 дн. |
| Експрес-доставлення | 2 | 2 |
| Помилки | 5 | 5 |

Результат:

```text
Коректних записів: 3
Середня вага: 4.43 кг
Найбільший термін: 4 дн.
Експрес-доставлень: 2
Помилок: 5
```

Попередні контрольні показники не змінилися. Звіт доповнено результатами Stream API.

## Тестування

До Lab 4:

```text
79 тестів
```

Після Lab 4:

```text
Tests run: 101, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Етап | Додано тестів | Загальна кількість |
|---|---:|---:|
| Lab 3 | — | 79 |
| Рівень 1 | 6 | 85 |
| Рівень 2 | 13 | 98 |
| Завдання із зірочкою | 3 | 101 |

Перевірено:

- усі 5 Stream API запитів;
- порожні колекції;
- фільтрацію за статусом;
- дублікати;
- статистику;
- top-N;
- сортування за номером при однаковій вазі;
- `n = 0`;
- `n = 1`;
- завелике N;
- від'ємне N;
- знайдений та відсутній Optional;
- відсутність мутації;
- дворівневе `groupingBy`;
- усі попередні тести Lab 1–3.

## Maven, SpotBugs і JAR

**Тести:**

```powershell
.\mvnw.cmd test
```

**Повна перевірка:**

```powershell
.\mvnw.cmd clean verify
```

**Пакування:**

```powershell
.\mvnw.cmd package
```

Результат:

```text
Tests run: 101, Failures: 0, Errors: 0, Skipped: 0
BugInstance size is 0
Error size is 0
No errors/warnings found
BUILD SUCCESS
```

**JAR:**

```text
target/lab01-4.0.0.jar
```

**Запуск:**

```powershell
java -jar target\lab01-4.0.0.jar --input data\input.csv --output out\report-lab4.txt
```

Запуск із кодуванням UTF-8:

```powershell
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -jar target/lab01-4.0.0.jar
```

**Версія:**

```powershell
java -jar target\lab01-4.0.0.jar --version
```

Результат:

```text
lab01 4.0.0
```

## Автоматичне версіонування

Єдине джерело версії:

```text
pom.xml
```

Версія проєкту:

```xml
<version>4.0.0</version>
```

Maven автоматично підставляє версію з `pom.xml` до маніфесту JAR:

```xml
<Implementation-Version>${project.version}</Implementation-Version>
```

У класі `Main` версія отримується через:

```java
Main.class.getPackage().getImplementationVersion()
```

Ім'я JAR формується автоматично:

```xml
<finalName>${project.artifactId}-${project.version}</finalName>
```

У CI версія визначається через:

```text
project.version
```

Отримане значення використовується для перевірки `--version`, відповідності Git-тегу та завантаження JAR artifact.

## GitHub Actions

CI налаштовано на трьох операційних системах:

- Ubuntu — `ubuntu-latest`;
- Windows — `windows-latest`;
- macOS — `macos-latest`.

На кожній операційній системі передбачено:

- встановлення Java 21;
- використання Maven Wrapper;
- виконання `clean verify`;
- запуск усіх модульних тестів;
- статичний аналіз коду через SpotBugs;
- автоматичне визначення версії проєкту;
- перевірку результату `--version`;
- перевірку відповідності Git-тегу версії проєкту;
- завантаження виконуваного JAR як GitHub Actions artifact.

Повний успішний matrix-run створює:

```text
3 JAR artifacts
```

Очікуваний результат перевірки версії:

```text
lab01 4.0.0
```

Віддалені перевірки рівнів 1 та 2 пройдено успішно.

Фінальна локальна перевірка версії 4.0.0 із 101 тестом
завершилася успішно. Фінальна віддалена перевірка
ще не виконана.

## GitHub Issues

Для Lab 4 створено такі Issues:

- **#47** — Lab 4 Level 1: Basic Stream API queries and tests;
- **#49** — Lab 4 Level 2: Advanced Stream API queries, Optional and engineering tests;
- **#51** — Lab 4 Level 3: Full CI cycle, documentation and release 4.0.0.

Фінальний Pull Request передбачає об'єднання гілок:

```text
lab4-level3 -> main
```

В описі фінального Pull Request:

```text
Closes #51
```

Після успішного проходження перевірок та merge
буде створено Git-тег:

```text
v4.0.0
```

## Підсумок

У Lab 4:

- реалізовано всі 5 обов'язкових запитів Stream API;
- реалізовано пошук посилки за номером через `Optional`;
- інтегровано запити Stream API до класу `ParcelReport`;
- розширено предметну модель габаритами та статусом доставлення;
- реалізовано групування посилок за містом із визначенням їх кількості;
- реалізовано обчислення статистичних показників за вагою посилок;
- реалізовано top-5 посилок за спаданням ваги;
- другий критерій top-N працює за номером посилки;
- додано тести для граничних значень N;
- реалізовано дворівневе `groupingBy` ⭐;
- перевірено відсутність мутації вхідної колекції ⭐;
- кількість тестів збільшено з 79 до 101;
- усі попередні та нові тести проходять успішно;
- SpotBugs не виявляє дефектів;
- контрольні показники Lab 3 збережено;  
- `pom.xml` є єдиним джерелом версії проєкту;
- CI налаштовано на Ubuntu, Windows і macOS;
- налаштовано публікацію 3 JAR artifacts.
- версію проєкту оновлено до 4.0.0;

### Виправлення — версія 4.0.1

У межах Issue #54 виконано повний перехід агрегатних обчислень на Java Stream API.

Основні зміни:

- Обчислення сумарної та середньої ваги через DoubleSummaryStatistics.
- Визначення найбільшого терміну доставлення через mapToInt() та max().
- Підрахунок експрес-доставлень через filter() та count().
- Обробка вхідних рядків через IntStream.
- Усунення явних циклів у класі ParcelReport.
- Використання Arrays.stream() у класі PolymorphismDemo.
- Збереження циклу в Main для обробки аргументів командного рядка.

Результати локальної перевірки:

- Tests run: 101.
- Failures: 0.
- Errors: 0.
- Skipped: 0.
- SpotBugs — 0 дефектів.
- Maven — BUILD SUCCESS.
- Контрольні показники програми залишилися незмінними.

Версія проєкту: `4.0.1`.

Виконуваний JAR: `lab01-4.0.1.jar`.

Пов'язаний Issue: [#54](https://github.com/igorok-1715/kzplab01-mishchenko/issues/54).

---

# Лабораторна робота №5

**Дисципліна:** Кросплатформні засоби програмування  
**Варіант:** №15  
**Предметна область:** доставлення посилок  
**Java:** 21
**Версія:** 5.0.1
**Гілка виправлень:** lab5-fix

## Основні зміни

У лабораторній роботі №5 реалізовано параметризоване сховище, власний виняток, CSV-анотацію, універсальні експортери через Reflection API, файловий CSV-імпорт та перевірку round-trip.

У версії 5.0.1 додатково усунено п'ять зауважень викладача відповідно до Issue #62.

Основні компоненти:

- `Repository<T>`
- `DataStorageException`
- `CsvColumn`
- `ParcelRecord`
- `Exporter<T>`
- `CsvExporter<T>`
- `CsvParser`
- `ParcelCsvStorage`
- `JsonExporter<T>`
- `CsvFieldResolver`
- `ExportDemo`
- `CsvBenchmark`
- `Main`

## Repository

Для зберігання даних використовується параметризоване сховище:

```java
Repository<T>
```

Основні методи:

- `save(T item)` — збереження запису;
- `findById(String id)` — пошук за ключем;
- `findAll()` — отримання всіх записів;
- `find(Predicate<? super T> predicate)` — пошук за заданою умовою;
- `deleteById(String id)` — видалення запису;
- `size()` — отримання кількості записів;
- `clear()` — очищення сховища.

Для визначення ключа використовується функціональний інтерфейс `Function<T, String>`.

Приклад створення сховища:

```java
Repository<ParcelRecord> repository =
        new Repository<>(ParcelRecord::trackingNumber);
```

Приклад пошуку посилок за Predicate:

```java
List<ParcelRecord> inTransit = repository.find(
        parcel -> parcel.status() == ParcelStatus.IN_TRANSIT
);
```

Пошук реалізовано через Stream API:

```java
storage.values().stream()
        .filter(predicate)
        .toList();
```

Сховище забезпечує типобезпечну роботу з об'єктами, перевірку ключів, пошук записів та обробку некоректних аргументів.

Raw types не використовуються.

## ParcelRecord

Предметна модель реалізована за допомогою Java record.

Поля:

```java
String trackingNumber
double weightKg
String dimensions
String city
ParcelStatus status
```

Ключ запису:

```java
trackingNumber
```

Для статусу доставлення використовується перелічуваний тип `ParcelStatus`:

- `UNKNOWN`
- `CREATED`
- `IN_TRANSIT`
- `DELIVERED`

### Перевірка інваріантів

У версії 5.0.1 реалізовано компактний канонічний конструктор `ParcelRecord`.

Конструктор перевіряє:

- номер посилки не може бути null або порожнім;
- вага повинна бути додатним скінченним числом;
- вага не може дорівнювати нулю;
- вага не може бути NaN або нескінченністю;
- габарити не можуть бути null або порожніми;
- місто не може бути null або порожнім;
- статус доставлення не може бути null.

У разі порушення інваріантів генерується `IllegalArgumentException`.

Перевірка виконується незалежно від способу створення об'єкта: безпосередньо через конструктор або під час імпорту CSV.

Для відновлення записів реалізовано:

- `fromCsv(String)`
- `fromCsvFields(List<String>)`

Під час CSV-імпорту додатково перевіряється кількість полів, формат числових значень та коректність статусу доставлення.

Методи `equals()` та `hashCode()` автоматично надаються механізмом Java record.

## @CsvColumn та Reflection API

Анотація `@CsvColumn` реалізована відповідно до вимог методичних матеріалів:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface CsvColumn {
    String value();
}
```

Метод `value()` визначає назву колонки під час експорту.

Приклад використання:

```java
@CsvColumn("Номер")
String trackingNumber
```

Поля предметної моделі:

| Java-поле | Назва колонки |
|---|---|
| trackingNumber | Номер |
| weightKg | Вага |
| dimensions | Габарити |
| city | Місто |
| status | Статус |

Анотовані поля знаходяться через Reflection API.

Сортування виконується за назвою Java-поля:

```java
Comparator.comparing(Field::getName)
```

Фактичний порядок полів:

1. city
2. dimensions
3. status
4. trackingNumber
5. weightKg

Параметри `name()` та `order()` попередньої реалізації вилучено.

Фактичний CSV-заголовок:

```csv
Місто,Габарити,Статус,Номер,Вага
```

Однаковий механізм визначення полів використовується у CSV та JSON експортерах.

## CSV та UTF-8

Для файлових операцій використовуються:

- `Path`
- `Files`
- `StandardCharsets.UTF_8`

CSV-експортер підтримує екранування:

- ком;
- подвійних лапок;
- LF;
- CRLF;
- CR;
- багаторядкових полів.

Приклад складного значення:

```text
Львів, відділення "№1"
Україна
```

Після CSV-експорту:

```csv
"Львів, відділення ""№1""
Україна",50x40x30,DELIVERED,P002,10.0
```

Спеціальні символи коректно екрануються та відновлюються під час повторного імпорту.

## Файловий CSV-імпорт та експорт

У версії 5.0.1 створено клас:

```java
ParcelCsvStorage
```

Основні методи:

```java
exportToFile(List<ParcelRecord> parcels, Path path)
```

```java
importFromFile(Path path)
```

Для читання фізичного CSV-файла використовується:

```java
String content = Files.readString(
        path, StandardCharsets.UTF_8);
```

Після читання вміст передається до CSV-парсера:

```java
List<List<String>> records =
        CsvParser.parse(content);
```

Під час імпорту виконується:

1. Читання фізичного файла у UTF-8.
2. Розбір CSV-записів.
3. Перевірка наявності заголовка.
4. Перевірка відповідності заголовка структурі моделі.
5. Відновлення об'єктів ParcelRecord.
6. Перевірка інваріантів записів.
7. Повернення колекції відновлених об'єктів.

Вхідний файл:

```text
data/parcels.csv
```

Вміст файла:

```csv
Місто,Габарити,Статус,Номер,Вага
Львів,20x15x10,IN_TRANSIT,P001,2.5
Київ,50x40x30,DELIVERED,P002,10.0
Одеса,15x10x5,IN_TRANSIT,P003,0.8
Харків,30x20x15,CREATED,P004,4.2
Дніпро,25x20x10,DELIVERED,P005,3.5
```

## Інтеграція у головний сценарій

Файловий CSV-імпорт та експорт інтегровано безпосередньо у клас `Main`.

Під час запуску програми без аргументів виконується основний сценарій лабораторної роботи №5:

1. Імпорт посилок із файла `data/parcels.csv`.
2. Завантаження записів у Repository.
3. Пошук посилок за Predicate.
4. Експорт записів у CSV.
5. Експорт записів у JSON.
6. Повторний імпорт експортованого CSV-файла.
7. Перевірка рівності початкових та відновлених записів.

Попередній сценарій формування звіту лабораторних робіт №1–4 збережено та доступний через аргументи `--input` і `--output`.

Додаткові аргументи:

| Аргумент | Призначення |
|---|---|
| --help | Виведення довідки |
| --version | Виведення версії |
| --input | Вхідний файл попереднього сценарію |
| --output | Вихідний текстовий звіт |
| --csv-input | Вхідний CSV-файл лабораторної №5 |
| --export-dir | Каталог для CSV та JSON експорту |

## Round-trip

Реалізовано повний цикл файлового перетворення та відновлення даних:

```text
Вхідний CSV-файл
        |
        v
ParcelCsvStorage.importFromFile()
        |
        v
CsvParser
        |
        v
ParcelRecord
        |
        v
Repository<ParcelRecord>
        |
        v
ParcelCsvStorage.exportToFile()
        |
        v
Експортований CSV-файл
        |
        v
ParcelCsvStorage.importFromFile()
        |
        v
Відновлені ParcelRecord
        |
        v
Перевірка equals()
```

На відміну від попередньої реалізації, перевірка виконується через запис і повторне читання фізичного CSV-файла, а не лише через перетворення рядка в пам'яті.

Для файлового round-trip створено окремі модульні та інтеграційні тести.

Перевірено:

- відновлення одного запису;
- відновлення декількох записів;
- збереження українських символів;
- збереження ком та подвійних лапок;
- збереження LF та CRLF;
- відновлення багаторядкових полів;
- повторний імпорт експортованого файла;
- рівність початкових та відновлених об'єктів.

Результат контрольного запуску:

```text
Імпортовано посилок: 5
Посилок у дорозі: 2
Відновлено посилок: 5
Round-trip: SUCCESS
Початкові та відновлені дані збігаються.
```

## DataStorageException

Для опрацювання помилок сховища, CSV, файлових операцій та Reflection API використовується власний виняток:

```java
DataStorageException
```

Початкова причина винятку зберігається через:

```java
Throwable cause
```

Для отримання першопричини використовується:

```java
getCause()
```

Перевірено обробку таких ситуацій:

- некоректний ключ запису;
- дублювання ключа;
- null-значення;
- некоректний Predicate;
- неправильна кількість CSV-полів;
- неправильний формат числового значення;
- порушення інваріантів ParcelRecord;
- некоректний статус доставлення;
- некоректна структура CSV;
- незакриті подвійні лапки;
- неправильний заголовок CSV;
- порожній CSV-файл;
- відсутній вхідний файл;
- помилки читання та запису файлів.

Для помилок числового формату зберігається `NumberFormatException`.

Для порушення інваріантів під час CSV-імпорту зберігається `IllegalArgumentException`.

Для помилок файлових операцій зберігається `IOException`.

## Додаткове завдання

Створено спільний контракт:

```java
Exporter<T>
```

Через нього працюють:

```java
CsvExporter<T>
JsonExporter<T>
```

Обидва експортери використовують однакові поля з анотацією `@CsvColumn`.

JSON-експортер підтримує:

- рядкові значення;
- числові значення;
- логічні значення;
- null;
- екранування спеціальних символів;
- українські символи;
- явне кодування UTF-8.

Під час запуску головного сценарію створюються файли:

```text
target/exports/parcels.csv
target/exports/parcels.json
```

Приклад JSON-запису:

```json
[
  {
    "Місто": "Львів",
    "Габарити": "20x15x10",
    "Статус": "IN_TRANSIT",
    "Номер": "P001",
    "Вага": 2.5
  }
]
```

Перевірка структури JSON через PowerShell:

```powershell
Get-Content target/exports/parcels.json -Encoding UTF8 -Raw | ConvertFrom-Json
```

## Reflection cache

Реалізовано кешування reflection-полів через:

```java
CsvFieldResolver
```

Кешування дозволяє уникнути повторного пошуку та сортування анотованих полів під час експорту об'єктів.

Для порівняння продуктивності створено:

```java
CsvBenchmark
```

Запуск:

```powershell
java -cp target/lab01-5.0.1.jar ua.lpnu.kzp.CsvBenchmark
```

Параметри вимірювання:

- кількість посилок — 100 000;
- кількість прогрівальних ітерацій — 3;
- кількість вимірювань — 5;
- порівнюється час повного CSV-експорту з кешем та без кешу.

Результати попереднього вимірювання для версії 5.0.0:

| Вимірювання | З кешем, мс | Без кешу, мс |
|---|---:|---:|
| 1 | 58.062 | 80.430 |
| 2 | 46.571 | 78.946 |
| 3 | 43.351 | 79.117 |
| 4 | 44.702 | 78.088 |
| 5 | 44.062 | 76.848 |
| Середній час | 47.350 | 78.686 |

Результат попереднього вимірювання:

```text
Середній час з кешем: 47.350 мс
Середній час без кешу: 78.686 мс
Прискорення: 1.66 раза
Скорочення часу: 39.82%
Результати CSV-експорту однакові: true
```

Кешування reflection-полів дозволило скоротити час повного CSV-експорту без зміни вихідних даних.

У версії 5.0.1 механізм кешування збережено та адаптовано до нового порядку сортування полів.

Коректність результатів кешованого та некешованого експорту перевіряється автоматизованими тестами.

Результати продуктивності залежать від апаратного забезпечення та середовища виконання.

## Успадковані поля

Реалізовано підтримку анотованих полів `@CsvColumn` не лише в поточному класі, а й у його суперкласах.

Поля збираються з ієрархії класів через Reflection API та сортуються за назвою Java-поля.

Підтримка успадкованих полів використовується у:

- `CsvExporter<T>`;
- `JsonExporter<T>`.

Для перевірки реалізації використовуються автоматизовані тести `CsvFieldResolverTest`.

## Запуск програми

### Збірка проєкту

```powershell
.\mvnw.cmd clean verify
```

### Перевірка версії

```powershell
java -jar target/lab01-5.0.1.jar --version
```

Результат:

```text
lab01 5.0.1
```

### Запуск головного сценарію

```powershell
java -jar target/lab01-5.0.1.jar
```

Для коректного відображення українських символів у Windows PowerShell:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
$OutputEncoding = [System.Text.Encoding]::UTF8
java "-Dfile.encoding=UTF-8" "-Dstdout.encoding=UTF-8" "-Dstderr.encoding=UTF-8" -jar target/lab01-5.0.1.jar
```

### Запуск із зазначенням CSV-файла

```powershell
java -jar target/lab01-5.0.1.jar --csv-input data/parcels.csv
```

### Запуск із власним каталогом експорту

```powershell
java -jar target/lab01-5.0.1.jar --csv-input data/parcels.csv --export-dir target/check-exports
```

### Контрольний результат

```text
ЛАБОРАТОРНА РОБОТА №5
Варіант №15 — Доставлення посилок

1. Імпорт CSV
Імпортовано посилок: 5

2. Пошук за Predicate
Посилок у дорозі: 2
P001 — Львів
P003 — Одеса

3. Експорт CSV
CSV-файл: target\exports\parcels.csv

4. Експорт JSON
JSON-файл: target\exports\parcels.json

5. Повторний імпорт CSV
Відновлено посилок: 5

6. Перевірка Round-trip
Round-trip: SUCCESS
Початкові та відновлені дані збігаються.

Обробку успішно завершено.
```

### Перевірка створених файлів

```powershell
Get-ChildItem target/exports
```

Перегляд CSV:

```powershell
Get-Content target/exports/parcels.csv -Encoding UTF8
```

Перегляд JSON:

```powershell
Get-Content target/exports/parcels.json -Encoding UTF8
```

### Запуск попереднього сценарію

```powershell
java -jar target/lab01-5.0.1.jar --input data/input.csv --output out/report.txt
```

### Запуск benchmark

```powershell
java -cp target/lab01-5.0.1.jar ua.lpnu.kzp.CsvBenchmark
```

## Тестування

Динаміка кількості автоматизованих тестів:

| Етап | Кількість тестів |
|---|---:|
| До виконання Lab 5 | 101 |
| Після рівня 1 | 118 |
| Після рівня 2 | 156 |
| Після реалізації програмної частини рівня 3 | 164 |
| Після додаткового завдання | 170 |
| Після виправлення зауважень викладача | 200 |

У версії 5.0.1 додано 30 нових автоматизованих тестів.

Загалом у межах лабораторної роботи №5 кількість тестів збільшено зі 101 до 200.

Додано 99 тестів порівняно з початковим станом проєкту.

### Основні тестові класи

| Клас | Призначення |
|---|---|
| RepositoryTest | Перевірка сховища та Predicate |
| CsvColumnTest | Перевірка контракту анотації |
| CsvExporterTest | Перевірка CSV-експорту |
| CsvFieldResolverTest | Перевірка Reflection API, кешування та успадкування |
| ParcelRecordTest | Перевірка інваріантів, CSV-імпорту та round-trip |
| ParcelCsvStorageTest | Перевірка файлового імпорту та експорту |
| JsonExporterTest | Перевірка JSON-експорту |
| MainTest | Інтеграційна перевірка головного сценарію |

### Додаткові перевірки версії 5.0.1

- Пошук записів за Predicate.
- Пошук за умовою без збігів.
- Обробка null Predicate.
- Сортування полів за назвою Java-поля.
- Перевірка контракту `@CsvColumn.value()`.
- Перевірка інваріантів безпосередньо у конструкторі.
- Імпорт фізичного CSV-файла.
- Експорт фізичного CSV-файла.
- Повторний імпорт експортованих записів.
- Перевірка файлового round-trip.
- Перевірка UTF-8.
- Обробка некоректного CSV-заголовка.
- Обробка відсутнього файла.
- Інтеграційне тестування головної програми.
- Перевірка параметрів командного рядка.
- Перевірка сформованих CSV та JSON файлів.

Фінальний локальний результат:

```text
Tests run: 200, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Функціональність попередніх лабораторних робіт збережено.

## Maven, SpotBugs і JAR

Запуск тестів:

```powershell
.\mvnw.cmd test
```

Повна перевірка:

```powershell
.\mvnw.cmd clean verify
```

Пакування:

```powershell
.\mvnw.cmd package
```

Фінальний локальний результат для версії 5.0.1:

```text
Tests run: 200, Failures: 0, Errors: 0, Skipped: 0
BugInstance size is 0
Error size is 0
No errors/warnings found
BUILD SUCCESS
```

Час контрольної збірки:

```text
10.339 s
```

Виконуваний JAR:

```text
target/lab01-5.0.1.jar
```

Версія проєкту у pom.xml:

```xml
<version>5.0.1</version>
```

Перевірка версії виконуваного JAR:

```text
lab01 5.0.1
```

## GitHub Actions

CI налаштовано для трьох операційних систем:

| ОС | Перевірка |
|---|---|
| Ubuntu | Maven verify |
| Windows | Maven verify |
| macOS | Maven verify |

На кожній ОС передбачено:

- налаштування Java 21;
- використання Maven Wrapper;
- виконання автоматизованих тестів;
- статичний аналіз SpotBugs;
- пакування виконуваного JAR;
- перевірку версії JAR;
- перевірку відповідності Git tag версії проєкту;
- створення CSV-файла;
- створення JSON-файла;
- перевірку UTF-8 та різних line separators;
- публікацію GitHub Actions artifacts.

Для версії 5.0.0 кросплатформну перевірку було виконано.

Для версії 5.0.1 передбачено повторну перевірку CI після публікації виправлень.

Очікувані artifacts:

```text
lab01-5.0.1.jar
parcels.csv
parcels.json
```

## GitHub Issues

Для лабораторної роботи №5 створено:

| Issue | Зміст |
|---|---|
| #56 | Lab 5 Level 1: Generic Repository, Reflection API and CSV export |
| #58 | Lab 5 Level 2: Universal CSV exporter, parser and round-trip tests |
| #60 | Lab 5 Level 3: Full CI cycle, CSV and JSON artifacts, documentation and release 5.0.0 |
| #62 | Fix Lab 5 implementation according to teacher feedback |

Робота виконувалася в окремих гілках:

- `lab5-level1`;
- `lab5-level2`;
- `lab5-level3`;
- `lab5-fix`.

Pull Requests попередньої реалізації:

- #57 — реалізація рівня 1;
- #59 — реалізація рівня 2;
- #61 — реалізація рівня 3.

Для інтеграції виправлень версії 5.0.1 передбачено окремий Pull Request із прив'язкою:

```text
Closes #62
```

## Усунення зауважень викладача

У межах Issue #62 виконано виправлення лабораторної роботи №5.

| № | Зауваження | Реалізоване виправлення |
|---|---|---|
| 1 | Відсутній пошук за Predicate | Реалізовано Repository.find() та додано тести |
| 2 | CSV-імпорт та експорт не інтегровані у головний сценарій | Створено ParcelCsvStorage та інтегровано його у Main |
| 3 | Відсутня перевірка повторного імпорту експортованих даних | Додано файлові та інтеграційні round-trip тести |
| 4 | Некоректний контракт анотації | Реалізовано value() та сортування за назвою Java-поля |
| 5 | Канонічний конструктор не перевіряє інваріанти | Додано компактний канонічний конструктор із валідацією |

Результати локальної перевірки:

- [x] Реалізовано всі п'ять виправлень.
- [x] Додано 30 нових автоматизованих тестів.
- [x] Успішно виконано 200 JUnit 5 тестів.
- [x] SpotBugs — 0 помилок.
- [x] Maven BUILD SUCCESS.
- [x] Перевірено файловий round-trip.
- [x] Перевірено головний сценарій без аргументів.
- [x] Перевірено CSV та JSON файли.
- [x] Оновлено версію до 5.0.1.

## Підсумок

У лабораторній роботі №5:

- створено параметризоване сховище Repository;
- реалізовано пошук за Predicate;
- реалізовано власний DataStorageException;
- створено предметну модель ParcelRecord;
- забезпечено перевірку інваріантів у канонічному конструкторі;
- реалізовано контракт @CsvColumn.value();
- реалізовано сортування за назвою Java-поля;
- створено універсальний CSV-експортер;
- реалізовано CSV-парсер;
- створено файлове сховище ParcelCsvStorage;
- інтегровано CSV-імпорт та експорт у головну програму;
- забезпечено використання UTF-8;
- реалізовано CSV escaping;
- забезпечено підтримку LF, CRLF та багаторядкових полів;
- реалізовано файловий round-trip;
- перевірено збереження першопричини винятків;
- створено JSON-експортер;
- реалізовано спільний контракт Exporter<T>;
- реалізовано reflection field cache;
- забезпечено підтримку успадкованих полів;
- збережено функціональність Lab 1–4;
- кількість тестів збільшено зі 101 до 200;
- усунуто п'ять зауважень викладача;
- підтверджено успішне виконання Maven verify;
- підтверджено відсутність помилок SpotBugs;
- версію проєкту оновлено до 5.0.1.

Попередній реліз:

```text
v5.0.0
```

Запланований Git-тег виправленої версії:

```text
v5.0.1
```

Виправлення підготовлено до інтеграції у головну гілку та повторної кросплатформної перевірки.
