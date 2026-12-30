# Real Estate｜房屋＆房貸模組

職訓局專題「個人資產負債 Dashboard」的房屋＆房貸模組（C 模組）。
使用者可以記錄自己的房地產與房貸，檢視房產總金額、房貸餘額、淨值與還款進度。

本模組可以獨立執行與展示，最後會把總覽資料提供給專題的總 Dashboard。

## 功能

| 功能       | 說明                                                                                                                               | 狀態    |
| ---------- | ---------------------------------------------------------------------------------------------------------------------------------- | ------- |
| 總覽頁     | 房產總金額、總房貸餘額、總淨值 KPI 卡片，房產占比圖，房產列表（含還款進度），點擊前往各別房產頁                                    | ✅ 完成 |
| 房貸計算   | 依本息平均攤還（銀行算法）產生攤還表，計算每月應繳、剩餘本金、已繳利息、還款進度                                                   | ✅ 完成 |
| 各別房產頁 | 單一房產的總價、房貸餘額、淨值、價格資訊、下一期應繳、房貸摘要、每月本金與利息長條圖                                               | ✅ 完成 |
| 新增房產   | 輸入基本資訊（名稱、屋齡、縣市與鄉鎮市區、坪數）與價格資訊（自備款、貸款金額、年利率、貸款年限、貸款開始日期），從銀行帳戶扣自備款 | 規劃中  |
| 繳房貸     | 使用者自己按「繳房貸」，選擇扣款帳戶，一次繳一期                                                                                   | 規劃中  |

設計重點：

- 總價不另外輸入，由「自備款 + 貸款金額」計算
- 貸款開始日期可以是過去的日期，以前的期數會自動「補登」為已繳（不扣款）
- 屋齡由使用者輸入，資料庫存成建成年份
- 房貸用銀行算法：每期利息、每月應繳都四捨五入到整數元，最後一期結清零頭，畫面上的數字一定加得起來
- 資料庫只存原始資料；總價、屋齡、已繳期數等都由後端計算

## 技術

| 分類     | 使用技術                                                |
| -------- | ------------------------------------------------------- |
| 後端     | Java 21、Spring Boot 4.1（Web MVC、Spring Data JPA）    |
| 資料庫   | MySQL 8.4、Flyway（建表與示範資料）                     |
| 前端     | HTML、JavaScript、Bootstrap + Tabler 模板、ECharts 圖表 |
| 測試     | JUnit 5、AssertJ、Spring Boot Test                      |
| 開發環境 | VS Code Dev Containers（Docker）                        |

## 專案結構

```
.
├─ .devcontainer/       開發容器設定（Java 21、Maven、MySQL）
├─ realestate/          Spring Boot 專案
│  ├─ pom.xml
│  └─ src/
│     ├─ main/java/com/finalproject/realestate/
│     │  ├─ controller/     API 入口
│     │  ├─ service/        業務邏輯、房貸計算
│     │  ├─ repository/     資料庫查詢
│     │  ├─ entity/         資料表對應的類別
│     │  ├─ dto/            API 回傳的資料格式
│     │  ├─ exception/      找不到資料時的例外（404）
│     │  └─ util/           計算工具
│     ├─ main/resources/
│     │  ├─ application.properties   資料庫連線設定
│     │  ├─ db/migration/            Flyway 建表與示範資料（V300～V304）
│     │  └─ static/
│     │     ├─ realestate/           房產模組的前端頁面（HTML、CSS、JS）
│     │     └─ vendor/               第三方套件（Tabler、ECharts）
│     └─ test/                       單元測試
└─ README.md
```

## 啟動方式

### 需要的工具

- Docker Desktop
- VS Code + Dev Containers 擴充套件

### 步驟

1. 用 VS Code 的「Dev Containers: Clone Repository in Container Volume」開啟這個 repo
2. 等容器建立完成（左下角顯示 `Dev Container: Java`）
3. 在 VS Code 的終端機執行：
   ```bash
   cd realestate
   ./mvnw spring-boot:run
   ```
   第一次啟動時，Flyway 會自動建立資料表並放入示範資料
4. 出現 `Started RealestateApplication` 後，用瀏覽器打開 `http://localhost:8080/realestate/index.html`，會看到總覽頁

> 瀏覽器打不開時：到 VS Code 下方的 **PORTS** 分頁，確認有 `8080`；沒有的話按 **Add Port** 輸入 `8080`。

### 執行測試

```bash
cd realestate
./mvnw test
```

## API

| 方法 | 網址                            | 說明                                                   | 狀態 |
| ---- | ------------------------------- | ------------------------------------------------------ | ---- |
| GET  | `/api/properties/summary`       | 房產筆數、房產總金額、總房貸餘額、總淨值、貸款成數     | ✅   |
| GET  | `/api/properties`               | 使用者所有房產的一覽（總價、房貸餘額、淨值、還款進度） | ✅   |
| GET  | `/api/properties/{id}`          | 單一房產的明細（基本資訊、價格、房貸摘要、下一期應繳） | ✅   |
| GET  | `/api/properties/{id}/schedule` | 攤還表：每一期的年月、本金、利息、房貸餘額             | ✅   |

`GET /api/properties/summary` 範例：

```json
{
  "count": 3,
  "totalPrice": 30500000,
  "remainingPrincipal": 12617522,
  "equity": 17882478,
  "ltvPercent": 41.4
}
```

`GET /api/properties` 範例（只列出第一筆）：

```json
[
  {
    "id": 1,
    "name": "板橋溫馨三房",
    "city": "新北市",
    "district": "板橋區",
    "totalPrice": 12000000,
    "hasMortgage": true,
    "remainingPrincipal": 8299953,
    "equity": 3700047,
    "paidPrincipalPercent": 13.5
  }
]
```

沒有房貸的房產，`remainingPrincipal` 為 `0`、`paidPrincipalPercent` 為 `null`。

`GET /api/properties/1/schedule` 範例（只列出第一期）：

```json
{
  "currentPeriod": 65,
  "totalPeriods": 360,
  "periods": [
    {
      "period": 1,
      "yearMonth": "2021-07",
      "principal": 18851,
      "interest": 17600,
      "balance": 9581149
    }
  ]
}
```

找不到房產時，明細與攤還表都回傳 `404`；沒有房貸的房產，攤還表也回傳 `404`。

## 資料庫

- MySQL 8.4（Dev Container 的 `db` 服務），資料庫 `wallet`
- 資料表：`properties`（房產）、`mortgages`（房貸，一間房產最多一筆）、`mortgage_payments`（繳款紀錄）、`accounts`（暫時的銀行帳戶，合併時會換成組員的帳戶模組）
- `V304__seed_demo_data.sql` 是開發用的示範資料：3 間房產、2 個帳戶

## 開發進度

| 步驟 | 內容                    | 狀態    |
| ---- | ----------------------- | ------- |
| 1    | 環境與專案建立          | ✅ 完成 |
| 2    | 第一支 API 與總覽頁 KPI | ✅ 完成 |
| 3    | 房貸計算核心與單元測試  | ✅ 完成 |
| 4    | 資料庫（JPA + Flyway）  | ✅ 完成 |
| 5    | 總覽頁完成              | ✅ 完成 |
| 6    | 各別房產頁（明細頁）    | ✅ 完成 |
| 7    | 帳戶＋新增房產＋繳房貸  | 未開始  |
| 8    | 整合與交付              | 未開始  |

## Git 分支

每個步驟開一條分支（例如 `step1-setup`），完成後合併回 `main`，所以 `main` 永遠是可以執行的版本。
