# Лаборатори 12 — Загварт суурилсан тест ба мини model checker

- Нэр: Ч. Мөнхбаяр
- Оюутны код: B242270045

## Ажлын орчин

Тестүүдийг VirtualBox дахь Ubuntu дээр ажиллуулсан. Эх кодыг shared folder-оос `/home/muba/programming-quality-lab12-fsm` руу хуулж, Linux-ийн өөрийн файлын систем дээр build хийсэн. `java -version`:

```text
openjdk version "17.0.20.1" 2026-08-18
OpenJDK Runtime Environment (build 17.0.20.1+1-1-24.04-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.20.1+1-1-24.04-Ubuntu, mixed mode, sharing)
```

`mvn -version`:

```text
Apache Maven 3.10.0 (c43a36b8d67be7e0805a411bc0898af1a51f5472)
Maven home: /home/muba/Desktop/WinLab07/ProgrammingQuality/Lab001/.tools/apache-maven-3.10.0
Java version: 17.0.20.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8, time zone: Asia/Ulaanbaatar
OS name: "linux", version: "7.0.0-42-generic", arch: "amd64", family: "unix"
```

## A. Төлөвийн загвар

Диаграм нь `GumballMachine.java`-ийн толгойн спецификацийг дагана. `turnCrank`-ийн guard нь бохь гаргахын **өмнөх** үлдэгдлийг заана. Сумын төгсгөл дэх `true`/`false` нь event-ийн буцаах утга.

```mermaid
stateDiagram-v2
    [*] --> IDLE : new GumballMachine(n) [n > 0] / hasCoin=false
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0] / hasCoin=false

    IDLE --> READY : insertCoin / hasCoin=true, true
    IDLE --> IDLE : ejectCoin / өөрчлөлтгүй, false
    IDLE --> IDLE : turnCrank / өөрчлөлтгүй, false
    IDLE --> IDLE : refill(n) [n > 0] / gumballs+=n, true

    READY --> READY : insertCoin / илүү зоос буцаана, false
    READY --> IDLE : ejectCoin / hasCoin=false, true
    READY --> IDLE : turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false, true
    READY --> READY : refill(n) [n > 0] / gumballs+=n, true

    SOLD_OUT --> SOLD_OUT : insertCoin / зоос буцаана, false
    SOLD_OUT --> SOLD_OUT : ejectCoin / өөрчлөлтгүй, false
    SOLD_OUT --> SOLD_OUT : turnCrank / өөрчлөлтгүй, false
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n, true
```

Нийт **13 шилжилт**, эхлэлийн **2 сум** бий: IDLE-ээс 4, READY-гээс 5, SOLD_OUT-оос 4. `refill(n <= 0)` нь аль ч төлөвт `false` буцааж, бүх талбарыг хэвээр үлдээнэ; үүнийг B хэсгийн хүснэгтэд тусад нь тэмдэглэнэ.

Шалгах инвариантууд:

- I1: `gumballs >= 0`.
- I2: `(state == SOLD_OUT) == (gumballs == 0)`.
- I3: `hasCoin == (state == READY)`.

## B. Шилжилтийн тестүүд

Guard-ийн үлдэгдэл нь event-ээс өмнөх утга. Методын нэр бүр `GumballMachineTest.java`-д бий.

| № | Эх төлөв | Event | Guard | Очих төлөв | Тестийн нэр |
| --- | --- | --- | --- | --- | --- |
| Э1 | эхлэл | constructor(n) | n > 0 | IDLE | `positiveStockStartsIdle` |
| Э2 | эхлэл | constructor(n) | n == 0 | SOLD_OUT | `zeroStockStartsSoldOut` |
| 1 | IDLE | insertCoin | — | READY | `idleInsertCoinBecomesReady` |
| 2 | IDLE | ejectCoin | — | IDLE | `idleEjectCoinIsIgnored` |
| 3 | IDLE | turnCrank | — | IDLE | `idleTurnCrankIsIgnored` |
| 4 | IDLE | refill(n) | n > 0 | IDLE | `idleRefillStaysIdle` |
| 5 | READY | insertCoin | — | READY | `readyInsertCoinIsIgnored` |
| 6 | READY | ejectCoin | — | IDLE | `readyEjectCoinBecomesIdle` |
| 7 | READY | turnCrank | gumballs > 1 | IDLE | `readyTurnCrankWithStockBecomesIdle` |
| 8 | READY | turnCrank | gumballs == 1 | SOLD_OUT | `readyTurnCrankLastGumballBecomesSoldOut` |
| 9 | READY | refill(n) | n > 0 | READY | `readyRefillStaysReady` |
| 10 | SOLD_OUT | insertCoin | — | SOLD_OUT | `soldOutInsertCoinIsIgnored` |
| 11 | SOLD_OUT | ejectCoin | — | SOLD_OUT | `soldOutEjectCoinIsIgnored` |
| 12 | SOLD_OUT | turnCrank | — | SOLD_OUT | `soldOutTurnCrankIsIgnored` |
| 13 | SOLD_OUT | refill(n) | n > 0 | IDLE | `soldOutRefillBecomesIdle` |

Нэмэлт мөр: дурын төлөвт `refill(n <= 0)` нь `false`, өөрчлөлтгүй — `nonPositiveRefillLeavesMachineUnchanged` тест 3 төлөв, 2 утгаар нийт 6 удаа ажиллана. `negativeInitialStockIsRejected` нь сөрөг эхний үлдэгдлийг хориглосныг шалгана.

`mvn clean test`-ийн [бүтэн гаралт](results/mvn-test-B.txt):

```text
Tests run: 22, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

13 шилжилтийг тус бүр өөр тест ажиллуулсан тул сонгосон загварын шилжилтийн хамралт **13/13 буюу 100%**. Тестүүд тухайн event-ийн буцаах утга, очих төлөв, үлдэгдэл, гаргасан бохины тоо зөв байгааг шалгасан. Энэ нь бүх дараалал, бүх оролт болон талбаруудын хоорондын бүх хамаарал зөв гэсэн баталгаа болохгүй; шилжилт бүрд I3-ыг тусад нь шалгаагүй.
