# Лаборатори №11: Mutation testing — PIT-ээр тестийн чанараа хэмжих

- **Овог нэр:** Мөнх-Оргил
- **Оюутны код:** B242270130
- **Хичээл:** F.CSA313 — Программ хангамжийн чанарын баталгаа ба тест (2026)

```
$ java --version
openjdk 17.0.20.1 2026-08-18
OpenJDK Runtime Environment (build 17.0.20.1+1-1-26.04-Ubuntu)
OpenJDK 64-Bit Server VM (build 17.0.20.1+1-1-26.04-Ubuntu, mixed mode, sharing)

$ mvn --version
Apache Maven 3.9.12
Maven home: /usr/share/maven
Java version: 17.0.20.1, vendor: Ubuntu, runtime: /usr/lib/jvm/java-17-openjdk-amd64
Default locale: en_US, platform encoding: UTF-8
OS name: "linux", version: "7.0.0-38-generic", arch: "amd64", family: "unix"
```

## Эхний хэмжилт

### JaCoCo (`results/jacoco-start.csv`, `results/mvn-verify-start.txt`)

**Line 100% (25/25), Branch 38/41**

![JaCoCo start](images/jacoco-start.png)

### PIT (`results/pit-start.txt`)

```
>> Line Coverage (for mutated classes only): 25/25 (100%)
>> Generated 63 mutations Killed 17 (27%)
>> Mutations with no coverage 0. Test strength 27%
```

![PIT start](images/pit-start.png)

**Ажиглалт:** Line coverage 100% байхад mutation coverage ердөө 27% (63 мутантын 17-ийг л барьсан, 46 амьд үлдсэн). Энэ зөрүү нь тест кодын бүх мөрийг ажиллуулдаг ч assertion нь зөвхөн муж шалгадаг тул кодын зан төлөв өөрчлөгдсөнийг илрүүлж чадахгүй байгааг харуулна. Иймээс хамралт нь тестийн чанарыг хэмждэггүй, зөвхөн тест юуг дайрснийг хэмждэг.

## A: Амьд мутантуудын ангилал

Эхний хэмжилтэд 46 мутант амьд үлдсэн. PIT-ийн mutator бүрээр:

| Mutator | Generated | Killed | Survived |
| --- | --- | --- | --- |
| ConditionalsBoundary | 14 | 1 | 13 |
| RemoveConditional ORDER_IF | 14 | 4 | 10 |
| RemoveConditional ORDER_ELSE | 14 | 5 | 9 |
| EmptyObjectReturnVals | 5 | 0 | 5 |
| PrimitiveReturns | 4 | 0 | 4 |
| Math | 5 | 3 | 2 |
| RemoveConditional EQUAL_IF | 3 | 2 | 1 |
| RemoveConditional EQUAL_ELSE | 3 | 2 | 1 |
| Switch (experimental) | 1 | 0 | 1 |
| **Нийт** | **63** | **17** | **46** |

Амьд мутантуудыг мөрөөр нь ангилсан хүснэгт:

| Мөр | Мутаци (PIT-ийн тайлбар) | Ангилал | Арга хэмжээ |
| --- | --- | --- | --- |
| 20 | changed conditional boundary (`score < 0` → `<= 0`, `score > 100` → `>= 100`); removed conditional (шалгалт true/false болсон) | Тест дутуу | 0 ба 100 хүчинтэй оноо тул 0 → "F", 100 → "A" гэж шалгаж, -0.01 ба 100.01 exception шидэхийг шалгана |
| 23-26 | changed conditional boundary (`>= 90/80/70/60` → `>`); removed conditional ORDER_IF / ORDER_ELSE | Тест дутуу | Энэ өөрчлөлт 90, 80, 70, 60 оноонд өөр дүн буцаадаг тул зааг тест (90/89.99, 80/79.99, 70/69.99, 60/59.99) нэмнэ |
| 23-27 | replaced return value with "" (EmptyObjectReturnVals) | Тест дутуу | assertNotNull нь хоосон мөрийг ч хүлээн авдаг тул яг "A"/"B"/"C"/"D"/"F"-ийг assertEquals-аар шалгана |
| 31 | removed conditional (`scores == null`, `scores.length == 0`) | Тест дутуу | null болон хоосон массив тус бүрийг тусад нь шалгаж байгаа эсэхийг батална |
| 36-40 | experimental switch мутаци; Math: `total += 4/3/2/1` өөрчлөгдөх | Тест дутуу | gpa-ийн тест зөвхөн муж шалгадаг тул үсэг бүрийн голчийг яг утгаар (4.0/3.0/2.0/1.0/0.0) шалгана |
| 44 | Math: `total / scores.length` өөрчлөгдөх; replaced double return with 0.0 | Тест дутуу | Олон дүнтэй массивын голчийг assertEquals-аар шалгана |
| 48 | changed conditional boundary (`gpa < 0`, `gpa > 4`, `credits < 0`); removed conditional | Тест дутуу | gpa 0 ба 4, credits 0 хүчинтэй гэж шалгаж, -0.01 / 4.01 / -1 буруу гэж шалгана |
| 51 | removed conditional (`hasViolation`) | Тест дутуу | Зөрчилтэй үед ямар ч голч, кредитэд яг 0 болохыг assertEquals-аар шалгана |
| 52-54 | changed conditional boundary (`gpa >= 3.8`, `credits >= 15`, `gpa >= 3.4`, `credits >= 12`, `gpa >= 3.0`); removed conditional | Тест дутуу | Зааг бүрийн хоёр талаар (3.8/15, 3.4/12, 3.0) тест нэмнэ |
| 52-55 | replaced int return value with 0 (PrimitiveReturns) | Тест дутуу | assertTrue(0..100) нь 0-ийг ч хүлээн авдаг тул 100/70/50/0-ийг assertEquals-аар шалгана |

Ангилал бүрийн үндэслэл: эдгээр бүх өөрчлөлт нь кодын бодит зан төлөвийг (буцаах утга, зааг) өөрчилдөг тул equivalent биш, тестүүд нь л дутуу байсан.

> **Equivalent мутант (B2-ийн дараа амьд үлдсэн 4):** бүгд 36-р мөр (`switch (letterGrade(s))`, `gpa()` метод), `RemoveConditionalMutator_EQUAL_ELSE` — "replaced equality check with false". Java нь String switch-ийг `hashCode()`-оор салгаж дараа нь `equals()`-ээр шалгадаг. `letterGrade()` нь зөвхөн "A", "B", "C", "D", "F" буцаадаг бөгөөд hashCode нь давхцдаггүй (65, 66, 67, 68, 70). Тиймээс hash таарсан бол мөр заавал таарна, `equals` шалгалт илүү. Үүнийг устгасан ч гаралт ижил байх тул equivalent. Эдгээрийг хасвал 67/67 буюу Test Strength 100%.

## B: Тестүүдийг хүчтэй болгох

| Хэмжилт | Файл | Generated | Killed | Mutation Coverage | Test strength |
| --- | --- | --- | --- | --- | --- |
| Эхлэл | `results/pit-start.txt` | 63 | 17 | 27% | 27% |
| B1 (яг утгын assertEquals) | `results/pit-B1.txt` | 63 | 45 | 71% | 71% |
| B2 (+ зааг утгын тестүүд) | `results/pit-B2.txt` | 71 | 67 | 94% | 94% |

- **B1:** assertNotNull / assertTrue(муж)-ийг яг утгын assertEquals болгосон (letterGrade, gpa, scholarship).
- **B2:** 90/89.99, 80/79.99, 70/69.99, 60/59.99, 0, 100; scholarship 3.8/15, 3.4/12, 3.0; оролтын хязгаар (gpa 0/4, credits 0); switch-ийн бүх үсэг нэмсэн.

![PIT final](images/pit-final.png)

## C: Гар мутаци

`scholarship()` дахь `gpa >= 3.8` нөхцөлийг `gpa > 3.8` болгож гараар өөрчилсөн (`results/mvn-test-manual-mutant.txt`).

- Унасан тест: `ScholarshipCalculatorTest.scholarship_boundary_100` (мөр 119). Нийт 19 тестээс 1 нь унав (`Tests run: 19, Failures: 1`).
- Алдааны мөр: `expected: <100> but was: <70>`. 3.8 голч, 15 кредитэд 100% тэтгэлэг өгөх ёстой байтал `gpa > 3.8` болсон тул 70% буцсан.
- Дараа нь `git restore src/main` хийж мутацитай кодыг commit хийгээгүй.

**Өөрийн equivalent мутант:** `gpa()` дахь `default: break;` мөрийг устгав. "F" дүнгийн үед `total`-д юу ч нэмэгддэггүй бөгөөд default салаа устсан ч гаралт яг ижил байх тул ямар ч тест үүнийг барьж чадахгүй. Зан төлөв өөрчлөгдөхгүй учир equivalent мутант юм.

## Дүгнэлт

Line coverage нь тест кодын аль мөрийг ажиллуулсныг хэмждэг бол mutation score нь тест кодын алдааг илрүүлж чадах эсэхийг хэмждэг. Манай starter багц 100% line coverage-тай ч mutation coverage ердөө 27% байсан нь assertion сул байсныг харуулсан. Зааг утгын (>= → >) болон буцаах утгын мутантууд хамгийн их амьд үлдсэн. Яг утгын assertEquals ба зааг утгын тест нэмэхэд mutation score мэдэгдэхүйцээр өссөн (27% → 94%). Гар мутаци нь B2-ийн зааг тест үнэхээр ажилладгийг нотолсон. AI-гаар тест бичүүлбэл тест олон, бүх мөрийг дайрсан мэт харагдах боловч assertion нь сул байж болно. Тиймээс AI-ийн бичсэн тестийг mutation score-оор шалгаж, амьд мутантаар нь давтан сайжруулах хэрэгтэй.
