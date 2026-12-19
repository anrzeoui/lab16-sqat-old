# Лаб 16 — Эцсийн нэгтгэсэн даалгавар

F.CSA313 Программ хангамжийн чанарын баталгаа ба тест (2026 намар)

Кино театрын тасалбарын үнийн логик (TicketPricing) — спецификацитай,
гэхдээ хэрэгжүүлэлтэд ХЭД ХЭДЭН алдаа нуугдсан.

## Урсгал

1. **Тест дизайн** — `test-design.md`-д EP/BVA хүснэгт бөглөх
2. **Репо + CI** — branch protection, гурван хаалгатай `mvn -B verify`
3. **PR #1** — спецификациас тестүүд бичих → улаан → алдаа баримтжуулж засах → ногоон
4. **PR #2** — PIT mutation score хэмжиж сайжруулах
5. **Review** — `review-checklist.md`-ээр

## Командууд

```bash
mvn verify                                     # 3 хаалга: checkstyle + тест + хамралт(80%)
mvn test-compile org.pitest:pitest-maven:mutationCoverage   # тайлан: target/pit-reports/index.html (test-compile-гүй бол «No mutations found»)
```

Дэлгэрэнгүйг лабораторийн удирдамжаас харна уу.

## Олсон алдаанууд (PR #1)

9 тест унасан боловч алдаа нь кодын 3 өөр байрлалд байна. Мөрийн дугаар нь starter commit
([`a907845`](https://github.com/anrzeoui/lab16-sqat/blob/a907845/src/main/java/mn/edu/must/sqat/TicketPricing.java))-ийнх.
`expected/but was` мөрүүд `results/mvn-test-red.txt`-ээс.

| Алдаа № | Мөр / код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries` T5 (6 нас): `expected: <5000> but was: <0>` | Зааг (off-by-one) |
| 2 | `TicketPricing.java:42` `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries` T11 (65 нас): `expected: <4000> but was: <10000>` | Зааг (`>` ба `>=` андуурсан) |
| 3 | `TicketPricing.java:55` `price + price / 20` | Амралтын өдөр 20% нэмэгдэнэ; `price / 20` нь 5% | `weekendAddsTwentyPercent` T19: `expected: <12000> but was: <10500>`; мөн T18, T20 ба `weekendGroupPrice` T29-T32 | Тогтмол (буруу хуваагч) |
