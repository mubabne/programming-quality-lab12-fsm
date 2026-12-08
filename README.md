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
%%{init: {"flowchart": {"nodeSpacing": 60, "rankSpacing": 80}}}%%
stateDiagram-v2
    direction TB
    [*] --> IDLE : new GumballMachine(n) [n > 0] / hasCoin=false
    [*] --> SOLD_OUT : new GumballMachine(n) [n == 0] / hasCoin=false

    IDLE --> READY : insertCoin / hasCoin=true, true
    IDLE --> IDLE
    note left of IDLE
        IDLE → IDLE
        ejectCoin / өөрчлөлтгүй, false
        turnCrank / өөрчлөлтгүй, false
        refill(n) [n > 0] / gumballs+=n, true
    end note

    READY --> READY
    note left of READY
        READY → READY
        insertCoin / илүү зоос буцаана, false
        refill(n) [n > 0] / gumballs+=n, true
    end note
    READY --> IDLE : ejectCoin / hasCoin=false, true<br/>turnCrank [gumballs > 1] / бохь гаргана, hasCoin=false, true
    READY --> SOLD_OUT : turnCrank [gumballs == 1] / бохь гаргана, hasCoin=false, true

    SOLD_OUT --> SOLD_OUT
    note left of SOLD_OUT
        SOLD_OUT → SOLD_OUT
        insertCoin / зоос буцаана, false
        ejectCoin / өөрчлөлтгүй, false
        turnCrank / өөрчлөлтгүй, false
    end note
    SOLD_OUT --> IDLE : refill(n) [n > 0] / gumballs+=n, true
```

Нийт **13 шилжилт**, эхлэлийн **2 сум** бий: IDLE-ээс 4, READY-гээс 5, SOLD_OUT-оос 4. Ижил эхлэл, төгсгөлтэй шилжилтүүдийг нэг суманд бүлэглэсэн; мөр бүр нь тусдаа event, шилжилт. Өөр рүүгээ буцах сумны event-үүдийг тухайн төлөвийн хажуугийн тайлбарт жагсаасан. `refill(n <= 0)` нь аль ч төлөвт `false` буцааж, бүх талбарыг хэвээр үлдээнэ; үүнийг B хэсгийн хүснэгтэд тусад нь тэмдэглэнэ.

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

## C. Бүх богино дарааллын хайлт

`ExplorerTest.allSequencesUpToDepthFivePreserveInvariants` нь гүнийг 0-оос 5 хүртэл өсгөж, эхний үлдэгдэл 0, 1, 3 бүрд `insertCoin`, `ejectCoin`, `turnCrank`, `refill(2)` event-үүдийн бүх дарааллыг ажиллуулна. Нэг дараалал бүрийг шинэ машинаас эхлүүлнэ. Дарааллын төгсгөлд I1–I3-ыг шалгана; бүх богино prefix өөрөө хайлтад орсон тул урт дарааллын дундах зөрчил ч тухайн prefix дээр илэрнэ.

Хоосон дарааллыг оруулсан нийт тоо: `3 × (1 + 4 + 16 + 64 + 256 + 1024) = 4095`. Хайлтыг зөрчил дээр зогсоохгүй, харин хамгийн эхнийхийг хадгална. Гүн өсөх дараалалтай тул тэр жишээ хамгийн богино.

`mvn test -Dtest=ExplorerTest`-ийн [бүтэн гаралт](results/checker-bug.txt):

```text
Depth 0: checked=3, violations=0
Depth 1: checked=12, violations=0
Depth 2: checked=48, violations=1
Depth 3: checked=192, violations=7
Depth 4: checked=768, violations=35
Depth 5: checked=3072, violations=153
Total sequences checked: 4095
Violating sequences: 196
Shortest counterexample: initial=1, events=[insertCoin, turnCrank], violated=[I3], state=SOLD_OUT, gumballs=0, hasCoin=true, dispensed=1
Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

**Хамгийн богино сөрөг жишээ: эхний бохь 1, `insertCoin → turnCrank`.** Эцэст нь бохь 0, төлөв SOLD_OUT болсон ч `hasCoin=true` үлдэж I3 зөрчигдөнө. Гүн 0, 1-д зөрчилгүй, гүн 2-т анхны зөрчил олдсон нь богино болохыг харуулна. 196 гэдэг нь дор хаяж нэг инвариант зөрчсөн **дарааллын тоо**, тус тусын assertion-ы нийлбэр биш.

B хэсгийн `readyTurnCrankLastGumballBecomesSoldOut` мөн энэ хоёр event-ийг ажиллуулсан. Гэхдээ зөвхөн `true`, SOLD_OUT, үлдэгдэл 0, гаргасан бохь 1-ийг шалгасан тул мартагдсан `hasCoin` талбарыг анзаараагүй. Checker нь төлөв ба зоосны хамаарлыг I3-аар шалгаж алдааг барилаа.

## D1. Засварын өмнөх регресс тест

`lastGumballClearsCoinAfterInsertCoinThenTurnCrank` нь checker-ийн олсон жишээг энгийн JUnit тест болгосон. Эхний үлдэгдэл 1 үед `insertCoin`, `turnCrank` дуудаад SOLD_OUT, үлдэгдэл 0, гаргасан бохь 1, **`hasCoin=false`** гэдгийг шалгана.

Кодыг засахаас өмнө `mvn test -Dtest=GumballMachineTest` ажиллуулахад [улаан гаралт](results/mvn-test-regression-red.txt) хадгалагдсан:

```text
The spent coin must be cleared after the last gumball ==> expected: <false> but was: <true>
Tests run: 23, Failures: 1, Errors: 0, Skipped: 0
BUILD FAILURE
```

Унасан assert нь `assertFalse(m.hasCoin())`. Энэ шатанд `src/main` нь Starter-тай ижил хэвээр.

## D2. Засвар ба дахин шалгалт

`turnCrank()`-ийн сүүлийн бохь гарсан салаанд зоосны талбар цэвэрлэгдэхгүй байв. SOLD_OUT төлөвт орохын өмнө `hasCoin = false` нэмсэн. `src/main` дахь өөрчлөлт зөвхөн энэ нэг мөр:

```diff
         } else {
+            hasCoin = false;
             state = State.SOLD_OUT;
         }
```

`mvn test -Dtest=ExplorerTest`-ийн [цэвэр гаралт](results/checker-clean.txt):

```text
Depth 0: checked=3, violations=0
Depth 1: checked=12, violations=0
Depth 2: checked=48, violations=0
Depth 3: checked=192, violations=0
Depth 4: checked=768, violations=0
Depth 5: checked=3072, violations=0
Total sequences checked: 4095
Violating sequences: 0
Shortest counterexample: none
Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Дараах `mvn clean test`-ийн [бүтэн гаралт](results/mvn-test-final.txt):

```text
GumballMachineTest: Tests run: 23, Failures: 0, Errors: 0, Skipped: 0
ExplorerTest: Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
Tests run: 24, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Регресс тестийн тоо 23 хэвээр, харин унасан тест **1-ээс 0** болсон. Checker-ийн зөрчил **196-аас 0** болж, шалгасан дарааллын тоо **4095** хэвээр үлдсэн.

Энэ нь эхний үлдэгдэл 0, 1, 3, дөрвөн event, урт 0–5 гэсэн хүрээнд I1–I3 зөрчөөгүйг харуулна. Өөр эхний үлдэгдэл, `refill`-ийн бусад утга, урт дараалал, `int` overflow зэргийг энэ checker бүрэн хамраагүй. Иймээс «гүн 5 хүртэл зөрчилгүй» нь «ямар ч нөхцөлд алдаагүй» гэсэн ерөнхий баталгаа биш.

## Дүгнэлт

Загвараас гаргасан тестүүд 13 шилжилтийг тус тусад нь шалгаж, ямар event аль төлөвт хүргэхийг тодорхой болгосон. Эдгээр тест нь буцаах утга, үлдэгдэл, гаргасан бохины тоог шалгахад хэрэг болсон. Гэхдээ шилжилтийн 100% хамралт нь бүх талбарын хамаарал зөв гэсэн баталгаа болоогүй. Инвариант шалгалт нь талбаруудын хооронд үргэлж үнэн байх ёстой нөхцөлийг олон дараалал дээр шалгасан. Checker 4095 дарааллаас 196 зөрчил олж, хоёр event-тэй хамгийн богино жишээг гаргасан. Тэр жишээг регресс тест болгож, улаан гаралтыг хадгалсны дараа нэг мөрийн засвараар бүх 24 тест ногоон болсон. [TLA+ ба TLC](https://lamport.azurewebsites.net/tla/papers.html) шиг багаж нь системийг тусдаа спецификацаар илэрхийлж, олон хувьсагч, зэрэгцээ үйлдэлтэй төлөвийн орон болон инвариантуудыг шинжлэхэд энэ санааг өргөжүүлнэ. Гэсэн ч шалгах загвар, оролт, хязгаарыг зөв сонгох шаардлага хэвээр тул зөвхөн хязгаарласан хайлтаар бүх боломжит алдааг үгүйсгэж болохгүй.

## Дахин ажиллуулах

Java 17 буюу түүнээс шинэ JDK, Maven 3.6.3 буюу түүнээс шинэ хувилбар шаардлагатай. Compiler plugin-ийг 3.16.0 дээр тогтоосон тул build нь Maven-ийн хуучин default compiler-оос хамаарахгүй.

```bash
mvn clean test
mvn test -Dtest=ExplorerTest
```

Эцсийн код дээр хоёр команд хоёулаа амжилттай. Өмнөх улаан гаралтууд `results/`-д нотолгоо болж үлдсэн; эцсийн хувилбар зориуд унадаг тест агуулаагүй. Код, тайланг AI тусламжтай бэлтгэж, хадгалсан тестийн гаралтуудыг Ubuntu дээр бодитоор ажиллуулж шалгасан.
