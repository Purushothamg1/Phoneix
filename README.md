# 🔥 Phoenix Invoice — v2.0

**Production-quality offline Android invoice app. Jetpack Compose + Room + Material Design 3.**

Create a professional invoice and share via WhatsApp in under 30 seconds.

---

## ✨ What's inside

| Feature | Detail |
|---|---|
| 🏠 Dashboard | Revenue stats, pending amounts, recent invoices |
| ➕ Create Invoice | Compose UI, live totals, customer autocomplete |
| 📦 Items Table | Dynamic add/remove, inline editing, tax/discount per row |
| 💾 Room Database | Customers, invoices, items — all stored locally |
| 🎨 5 PDF Templates | Minimal Modern, GST Pro, Elegant Corporate, Compact Retail, Creative Bold |
| 💬 WhatsApp Share | PDF generated → WhatsApp opened with pre-filled message |
| 👥 Customers | Searchable customer list, auto-saved from invoices |
| ⚙️ Settings | Company profile, logo, invoice prefix, default tax, bank/UPI |
| 🔒 100% Offline | Zero internet dependency for core features |

---

## 📱 Build from iPad via GitHub Actions

### Step 1 — GitHub account
Go to [github.com](https://github.com) → sign up free

### Step 2 — New repository
`+` → New repository → name: `phoenix-invoice-v2` → Public → Create

### Step 3 — Upload files
- Download `PhoenixInvoiceV2.zip` → extract in iPad Files app
- In GitHub repo page → `uploading an existing file`
- Upload all files from the extracted folder maintaining paths

### Step 4 — Trigger build
Go to **Actions** tab → `Build Phoenix Invoice APK` → should auto-run on push

### Step 5 — Download APK
Actions → latest run → **Artifacts** → download `Phoenix-Invoice-DEBUG`

### Step 6 — Install
Send APK to Android phone → tap to install (allow unknown sources)

---

## 🏗 Architecture

```
com.phoenix.invoice/
├── data/
│   ├── db/entities/     Room entities (CompanyProfile, Customer, Invoice, InvoiceItem)
│   ├── db/dao/          DAOs for all queries
│   └── repository/      InvoiceRepository — single source of truth
├── ui/
│   ├── theme/           Material3 colors, typography, theme
│   ├── navigation/      Compose NavGraph
│   ├── screens/         Dashboard, CreateInvoice, Detail, History, Customers, Settings
│   ├── viewmodel/       InvoiceVM, DashboardVM, SettingsVM, HistoryVM
│   └── components/      Reusable Compose components
├── pdf/                 PdfGenerator (5 templates, Android Canvas)
└── utils/               Formatting, WhatsApp, date helpers
```

---

## 📂 PDF Save Location
```
Android/data/com.phoenix.invoice/files/PhoenixInvoices/Invoice-{number}.pdf
```

---

## 🛠 Local build (Android Studio)
```bash
git clone https://github.com/YOUR/phoenix-invoice-v2
cd phoenix-invoice-v2
./gradlew assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```
