# Лаборатори 12 — Загварт суурилсан тест ба мини model checker

- Нэр: Ч. Мөнхбаяр
- Оюутны код: B242270045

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
