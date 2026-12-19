# Лаборатори №16 — Эцсийн нэгтгэсэн даалгавар

**Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)  
**Оюутан:** Ө. Анар  
**Оюутны код:** B242270129  
**Review-ийн хэлбэр:** self-review (Required approvals = 0)

`results/versions.txt`:

```text
openjdk version "21.0.12.1" 2026-08-18
OpenJDK Runtime Environment (build 21.0.12.1+1-1-deb13u1-Debian)
OpenJDK 64-Bit Server VM (build 21.0.12.1+1-1-deb13u1-Debian, mixed mode, sharing)
Apache Maven 3.9.9
Maven home: /usr/share/maven
Java version: 21.0.12.1, vendor: Debian, runtime: /usr/lib/jvm/java-21-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "6.12.113+deb13-amd64", arch: "amd64", family: "unix"
```

Локал орчин JDK 21, CI нь Temurin JDK 17. `maven.compiler.release` = 17 тул хоёуланд нь Java 17-д зориулж хөрвүүлнэ.

## Төсөл

Кино театрын тасалбарын үнийн логик `TicketPricing`. Starter код нь 100% мөрийн хамралттай, 8 ногоон тесттэй
боловч спецификациас 3 газар зөрж байсан. Спецификациас тест гаргаж, алдаануудыг илрүүлж зассан.

| Үзүүлэлт | Starter | Эцсийн |
|---|---|---|
| Тест | 8 ногоон | 45 ногоон |
| Мөрийн хамралт | 18/18 (100%) | 18/18 (100%) |
| Mutation score | 23/31 (74%) | 32/32 (100%) |
| Мэдэгдэж буй алдаа | 3 | 0 |

```bash
mvn -B clean verify                                              # Checkstyle + тест + хамралт (80%)
mvn -B test-compile org.pitest:pitest-maven:mutationCoverage     # тайлан: target/pit-reports/index.html
```

## Тест дизайн

[`test-design.md`](test-design.md): 6 насны анги, finalPrice-ийн 6 нэмэлт анги, зааг утгууд, 34 мөртэй тестийн төлөвлөгөө.
Тестээс өмнө тусдаа commit-оор орсон ([`8aa0fb4`](https://github.com/anrzeoui/lab16-sqat/commit/8aa0fb4)), тестүүд дараагийн commit-д
([`9c11641`](https://github.com/anrzeoui/lab16-sqat/commit/9c11641)).

## Workflow

Ruleset `protect-main` (Active, target `main`): PR заавал, `build` шалгалт ногоон байх, force push хориотой,
bypass list хоосон. main руу шууд push хийхэд татгалзсан гаралт (`results/direct-push-rejected.txt`):

```text
remote: error: GH013: Repository rule violations found for refs/heads/main.
remote: - Changes must be made through a pull request.
remote: - Required status check "build" is expected.
 ! [remote rejected] main -> main (push declined due to repository rule violations)
```

| PR | Агуулга | CI |
|---|---|---|
| [#1](https://github.com/anrzeoui/lab16-sqat/pull/1) | Спецификацийн тестүүд, 3 алдааны засвар | [Улаан](https://github.com/anrzeoui/lab16-sqat/actions/runs/50506400647) → [ногоон](https://github.com/anrzeoui/lab16-sqat/actions/runs/50506531727) |
| [#2](https://github.com/anrzeoui/lab16-sqat/pull/2) | PIT, нэмэлт тестүүд | [Ногоон](https://github.com/anrzeoui/lab16-sqat/actions/runs/50506920835) |
| [#3](https://github.com/anrzeoui/lab16-sqat/pull/3) | Эцсийн тайлан | Checks хэсэгт |

PR-уудыг squash биш, merge commit-оор нийлүүлсэн. Ингэснээр "дизайн → улаан тест → засвар" дараалал main-ийн түүхэнд үлдсэн.

## Олсон алдаанууд (PR #1)

9 тест унасан боловч алдаа нь кодын 3 өөр байрлалд байна. Мөрийн дугаар нь starter commit
([`a907845`](https://github.com/anrzeoui/lab16-sqat/blob/a907845/src/main/java/mn/edu/must/sqat/TicketPricing.java))-ийнх.
`expected/but was` мөрүүд `results/mvn-test-red.txt`-ээс.

| Алдаа № | Мөр / код | Спецификаци юу гэдэг | Тест яаж барив | Төрөл |
|---|---|---|---|---|
| 1 | `TicketPricing.java:36` `if (age <= 6)` | 0-5 нас үнэгүй, 6-17 нас 5000 | `basePriceAtBoundaries` T5 (6 нас): `expected: <5000> but was: <0>` | Зааг (off-by-one) |
| 2 | `TicketPricing.java:42` `if (age > 65)` | 65-120 нас 4000 | `basePriceAtBoundaries` T11 (65 нас): `expected: <4000> but was: <10000>` | Зааг (`>` ба `>=` андуурсан) |
| 3 | `TicketPricing.java:55` `price + price / 20` | Амралтын өдөр 20% нэмэгдэнэ; `price / 20` нь 5% | `weekendAddsTwentyPercent` T19: `expected: <12000> but was: <10500>`; мөн T18, T20 ба `weekendGroupPrice` T29-T32 | Тогтмол (буруу хуваагч) |

Засварууд, тус бүр зөвхөн `src/main`-ийг өөрчилсөн: алдаа 1 [`d9fdb89`](https://github.com/anrzeoui/lab16-sqat/commit/d9fdb89),
алдаа 2 [`0c6dec8`](https://github.com/anrzeoui/lab16-sqat/commit/0c6dec8), алдаа 3 [`85cc589`](https://github.com/anrzeoui/lab16-sqat/commit/85cc589).
Унасан тестийн тоо 9 → 8 → 7 → 0 болж буурсан. Засварын дараах гаралт: `results/mvn-verify-fixed.txt` (35 тест ногоон).

## Review (PR #1)

`review-checklist.md`-ийн чиглэлээр:

| Олдвор | Чиглэл | Шийдвэр |
|---|---|---|
| [Алдаа 3-ын мөрийн дугаар буруу (54, үнэндээ 55)](https://github.com/anrzeoui/lab16-sqat/pull/1#discussion_r4988619212) | Зөв байдал | Зассан (`8452af4`) |
| [Exception-ы зөвхөн төрлийг шалгаж байна](https://github.com/anrzeoui/lab16-sqat/pull/1#discussion_r4988619393) | Тестүүд | PR #2-т зассан |
| [`20 / 100`, `85 / 100`-г нэртэй тогтмол болгох уу](https://github.com/anrzeoui/lab16-sqat/pull/1#discussion_r4988619592) | Уншигдах байдал | Няцаасан: нэг л удаа хэрэглэгдсэн, Javadoc-той шууд тулгагдана |
| [Классын Javadoc-ийн анхааруулга хуучирсан](https://github.com/anrzeoui/lab16-sqat/pull/1#discussion_r4988619734) | Уншигдах байдал | Зассан (`c0ad318`) |

## Mutation testing (PR #2)

| Үе | Generated | Killed | Score | Тест | Файл |
|---|---|---|---|---|---|
| Starter, 8 тест | 31 | 23 | 74% | 8 | `results/pit-start.txt` |
| Өмнөх (PR #1 merge хийсний дараа) | 32 | 32 | 100% | 35 | `results/pit-before.txt` |
| Дараах (PR #2-ын тестүүдтэй) | 32 | 32 | 100% | 45 | `results/pit-after.txt` |

Мутантын тоо 31-ээс 32 болсон нь алдаа 3-ын засвартай холбоотой: `price / 20` нь `price * 20 / 100` болж,
нэг арифметик үйлдэл нэмэгдсэн.

**Яагаад PR #2-ын өмнө амьд мутант үлдээгүй вэ?** Starter дээр амьд байсан 8 мутант бүгд PR #1-ийн тестүүдийн
шалгадаг газарт байсан. Мөрийн дугаар нь starter commit-ийнх:

| Starter дээр амьд байсан мутант | Яагаад амьд байсан | Одоо алж буй тест |
|---|---|---|
| 33-р мөр: `age < 0`-ийн зааг | 0 нас шалгаагүй | T2 |
| 33-р мөр: `age > 120`-ийн зааг | 120 нас шалгаагүй | T13 |
| 33-р мөр: `age > 120` нөхцөлийг үргэлж худал болгох | 120-оос их нас огт шалгаагүй | T14, T16, T34 |
| 36-р мөр: багачуудын зааг | 5, 6 нас шалгаагүй | T4 |
| 39-р мөр: `age <= 17`-ийн зааг | 17 нас шалгаагүй | T7 |
| 42-р мөр: ахмадын зааг | 65 нас шалгаагүй | T11 |
| 55-р мөр: нэмэгдлийн `/`-г `*` болгох | `weekendCostsMore` зөвхөн "их" гэдгийг шалгадаг | T18-T20 |
| 57-р мөр: `groupSize >= 10`-ыг үргэлж үнэн болгох | 10-аас бага бүлгийн яг үнийг шалгаагүй | T19, T23, T24 |

**PR #2-т нэмсэн тестүүд.** Score 100% байсан тул эдгээр нь score-ийг өсгөөгүй, PIT-ийн хэмждэггүй зүйлийг шалгана:

- Exception-ы мессежийг шалгадаг болгосон (T14-T16, T22, T33, T34). Нас ба `groupSize`-ийн шалгалт ижил төрлийн
  exception шиддэг тул аль нь ажилласныг төрлөөр нь ялгах боломжгүй байсан. Энэ дутууг PR #1-ийн review-ээр олсон.
- `TicketPricingPropertyTest`: доорх нэмэлт даалгавар (б).

## Нэмэлт даалгавар (б): property-based тест

`finalPrice`-ийн шинж чанаруудыг тогтмол seed-тэй санамсаргүй оролтоор шалгасан: үнэ сөрөг биш; бүлгийн үнэ
ганцаарчилсан үнээс ихгүй; амралтын өдөр энгийн өдрөөс хямдгүй; хөнгөлөлтийн нэг ангийн дотор бүлгийн хэмжээ
үнэд нөлөөлөхгүй. Эдгээр тестийг алдаатай starter код дээр мөн ажиллуулахад 10 тест бүгд ногоон гарсан
(`results/property-on-starter.txt`), өөрөөр хэлбэл 3 алдааны нэгийг ч бариагүй. Учир нь 5% нэмэгдэл ч, буруу насны
зааг ч эдгээр харьцааг зөрчихгүй. Иймд ийм ерөнхий шинж чанар нь яг утга шалгадаг BVA тестийг орлохгүй, зөвхөн нөхнө.

## Дүгнэлт

BVA техник 1 ба 2-р алдааг барьсан: тэд зөвхөн 6 ба 65 нас дээр илэрдэг тул ангийн дундаас авсан утгаар олдохгүй.
3-р алдааг EP-ийн "амралтын өдөр" анги дээр спецификациас тооцсон яг утгыг (12000) шалгаснаар олсон. Starter-ын 8 тест
юу ч олоогүй нь 3, 12, 30, 70 гэсэн аюулгүй нас сонгосон, мөн `weekendCostsMore` зөвхөн үнэ нэмэгдсэн эсэхийг шалгаж,
хэмжээг нь шалгаагүйтэй холбоотой. Мөрийн хамралт эхнээсээ 100% байсан бөгөөд энэ нь мөр бүр ажилласныг л хэлдэг,
үр дүн нь зөв эсэхийг хэлдэггүй. Mutation score харин 74% байж, зааг ба нэмэгдлийн хэмжээ шалгагдаагүйг яг мөрөөр нь
заасан. Гэхдээ PIT 5% нэмэгдлийг алдаа гэж хэлж чадахгүй, учир нь спецификацийг мэддэггүй, зөвхөн тестийн мэдрэг чанарыг
хэмждэг. Property тестүүд алдаатай код дээр ногоон гарсан нь ерөнхий шинж чанар яг утгын шалгалтыг орлохгүйг харуулсан.
9 тест унасан ч алдаа 3 байсан тул унасан тест бүрийг кодын мөртэй нь холбож шинжлэх шаардлагатай байлаа. Бодит ажилд
шаардлагаас EP/BVA хүснэгт гаргаж, тестийг улаан байхад нь PR-д оруулаад, засварыг тусдаа commit-оор хийх нь алдаа үнэхээр
байсан бөгөөд засагдсаныг нотолно. PIT-ийг бүх код дээр биш, үнэ тооцох мэт бизнесийн чухал логик дээр ажиллуулж, хамралт ба
branch protection-ийг CI-ийн доод шалгуур болгон хэрэглэх нь зүйтэй.

## AI-ийн ашиглалт

Claude (Anthropic, Claude Opus 5.5, Claude Code CLI)-ийг ашигласан: тест дизайн, тест ба засварын код, commit ба PR-ын
бэлтгэл, PR #1-ийн review-ийн сэтгэгдэл, энэ тайлангийн эх.
