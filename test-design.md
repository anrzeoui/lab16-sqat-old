# Лаб 16 — Тест дизайны хүснэгт (Хэсэг 1)

Тестийн үндэслэл: `TicketPricing.java`-гийн Javadoc дахь спецификаци. Хүлээгдэх үр дүн бүрийг
спецификациас гараар тооцсон, кодын буцааж буй утгаас аваагүй.

## 1. Equivalence partitioning — ангиуд

`basePrice(age)`:

| № | Анги | Муж | Хүлээгдэх үр дүн | Төлөөлөх утга |
|---|------|-----|------------------|---------------|
| E1 | Хүчингүй доод | age < 0 | IllegalArgumentException | -1 |
| E2 | Багачууд | 0 <= age <= 5 | 0 | 3 |
| E3 | Хүүхэд | 6 <= age <= 17 | 5000 | 12 |
| E4 | Том хүн | 18 <= age <= 64 | 10000 | 30 |
| E5 | Ахмад | 65 <= age <= 120 | 4000 | 70 |
| E6 | Хүчингүй дээд | age > 120 | IllegalArgumentException | 121 |

`finalPrice(age, weekend, groupSize)`-ийн нэмэлт хэмжигдэхүүнүүд:

| № | Анги | Муж/утга | Хүлээгдэх нөлөө |
|---|------|----------|-----------------|
| F1 | Энгийн өдөр | weekend = false | Суурь үнэ өөрчлөгдөхгүй |
| F2 | Амралтын өдөр | weekend = true | Суурь үнэ + 20% |
| F3 | Хүчингүй бүлэг | groupSize < 1 | IllegalArgumentException |
| F4 | Жижиг бүлэг | 1 <= groupSize <= 9 | Хөнгөлөлтгүй |
| F5 | Том бүлэг | groupSize >= 10 | Нэмэгдлийн дараах үнээс 15% хөнгөлөлт |
| F6 | Хүчингүй нас | age < 0 эсвэл age > 120 | basePrice-ийн IllegalArgumentException дамжина |

## 2. Boundary value analysis — зааг утгууд

| Зааг | Тестлэх утгууд | Яагаад |
|------|----------------|--------|
| -1 / 0 | -1, 0 | E1/E2: хүчингүй ба багачуудын зааг |
| 5 / 6 | 5, 6 | E2/E3: үнэгүйгээс 5000 руу шилжих зааг |
| 17 / 18 | 17, 18 | E3/E4: 5000-аас 10000 руу шилжих зааг |
| 64 / 65 | 64, 65 | E4/E5: 10000-аас 4000 руу шилжих зааг |
| 120 / 121 | 120, 121 | E5/E6: ахмад ба хүчингүйн зааг |
| int-ийн хязгаар | Integer.MIN_VALUE, Integer.MAX_VALUE | E1, E6-гийн хамгийн захын утга |
| groupSize 0 / 1 | 0, 1 | F3/F4: хүчингүй ба хамгийн бага зөв бүлэг |
| groupSize 9 / 10 | 9, 10 | F4/F5: хөнгөлөлт эхлэх зааг |
| weekend | false, true | Логик утга тул заагтай биш, хоёр утгыг бүрэн шалгана |

## 3. Тестийн төлөвлөгөө

Мөр бүр нэг JUnit тест (`@ParameterizedTest`-ийн нэг мөр мөн нэг тест). "Эхлэл" гэсэн мөр
`TicketPricingTest`-д аль хэдийн байгаа, үлдсэнийг `TicketPricingSpecTest`-д бичнэ.

| ID | Дуудлага | Хүлээгдэх үр дүн | EP/BVA эх | Хаана |
|----|----------|------------------|-----------|-------|
| T1 | basePrice(-1) | IllegalArgumentException | E1 зааг | Эхлэл |
| T2 | basePrice(0) | 0 | E2 доод зааг | Шинэ |
| T3 | basePrice(3) | 0 | E2 | Эхлэл |
| T4 | basePrice(5) | 0 | E2 дээд зааг | Шинэ |
| T5 | basePrice(6) | 5000 | E3 доод зааг | Шинэ |
| T6 | basePrice(12) | 5000 | E3 | Эхлэл |
| T7 | basePrice(17) | 5000 | E3 дээд зааг | Шинэ |
| T8 | basePrice(18) | 10000 | E4 доод зааг | Шинэ |
| T9 | basePrice(30) | 10000 | E4 | Эхлэл |
| T10 | basePrice(64) | 10000 | E4 дээд зааг | Шинэ |
| T11 | basePrice(65) | 4000 | E5 доод зааг | Шинэ |
| T12 | basePrice(70) | 4000 | E5 | Эхлэл |
| T13 | basePrice(120) | 4000 | E5 дээд зааг | Шинэ |
| T14 | basePrice(121) | IllegalArgumentException | E6 зааг | Шинэ |
| T15 | basePrice(Integer.MIN_VALUE) | IllegalArgumentException | E1 захын утга | Шинэ |
| T16 | basePrice(Integer.MAX_VALUE) | IllegalArgumentException | E6 захын утга | Шинэ |
| T17 | finalPrice(3, true, 1) | 0 | E2 + F2 | Шинэ |
| T18 | finalPrice(12, true, 1) | 6000 | E3 + F2 | Шинэ |
| T19 | finalPrice(30, true, 1) | 12000 | E4 + F2 | Шинэ |
| T20 | finalPrice(70, true, 1) | 4800 | E5 + F2 | Шинэ |
| T21 | finalPrice(30, false, 0) | IllegalArgumentException | F3 зааг | Эхлэл |
| T22 | finalPrice(30, false, -5) | IllegalArgumentException | F3 | Шинэ |
| T23 | finalPrice(30, false, 1) | 10000 | F1 + F4 доод зааг | Шинэ |
| T24 | finalPrice(30, false, 9) | 10000 | F1 + F4 дээд зааг | Шинэ |
| T25 | finalPrice(30, false, 10) | 8500 | F1 + F5 доод зааг | Эхлэл |
| T26 | finalPrice(30, false, 25) | 8500 | F1 + F5 | Шинэ |
| T27 | finalPrice(12, false, 10) | 4250 | E3 + F5 | Шинэ |
| T28 | finalPrice(70, false, 10) | 3400 | E5 + F5 | Шинэ |
| T29 | finalPrice(30, true, 9) | 12000 | F2 + F4 дээд зааг | Шинэ |
| T30 | finalPrice(30, true, 10) | 10200 | F2 + F5 доод зааг | Шинэ |
| T31 | finalPrice(12, true, 10) | 5100 | E3 + F2 + F5 | Шинэ |
| T32 | finalPrice(70, true, 10) | 4080 | E5 + F2 + F5 | Шинэ |
| T33 | finalPrice(-1, false, 1) | IllegalArgumentException | F6 доод | Шинэ |
| T34 | finalPrice(121, true, 10) | IllegalArgumentException | F6 дээд | Шинэ |

Тооцооны жишээ (T30): 10000 + 10000 × 20% = 12000, дараа нь 12000 × 85% = 10200.

Хязгаарлалт: одоогийн суурь үнүүд (0, 4000, 5000, 10000) дээр нэмэгдэл ба хөнгөлөлтийн дарааллыг
сольсон ч үр дүн ижил гарна (8500 × 1.2 = 10200). Иймд "нэмэгдлийн ДАРААХ үнээс" гэсэн дарааллыг
эдгээр тестээр ялгаж шалгах боломжгүй.
