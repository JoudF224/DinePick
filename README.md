# 🎡 Dine & Pick Wheel

**Can't decide where to eat? Let the wheel pick.**

Dine & Pick Wheel is a native Android application that helps users decide where to eat. The user picks a food category, spins an animated wheel that randomly chooses a restaurant from that category, then views the restaurant's details and opens its exact branch in Google Maps. An administrator manages the categories and restaurants, and all data is stored locally in an SQLite database.

> CS 526 – Mobile Application Programming · Term Project · Group 1
> Instructor: Ms. Maha Nasser, CCSIT – Imam Abdulrahman Bin Faisal University

---

## ✨ Features

### 👤 User
- Sign up and log in (the session is kept until the user logs out)
- Browse food categories: Burger, Italian & Pasta, Coffee & Desserts, and Traditional & Rice
- View the restaurants of a category and their details
- Spin an animated wheel that randomly picks a restaurant from the chosen category
- Open the selected restaurant's exact branch in Google Maps
- The Google Maps button is disabled automatically when there is no internet connection

### 🛠️ Admin
- Separate admin login
- Dashboard with the number of categories and restaurants
- Add, rename, and delete categories
- Add, edit, and delete restaurants, with filter chips by category
- Test a Google Maps link before saving it
- Every delete asks for confirmation first

---

## 🧱 Built With

| Technology | Use |
|---|---|
| **Java 11** | Application logic |
| **XML** | Screen layouts, colors, and themes |
| **SQLite** | Local database (`DatabaseHelper`) |
| **SharedPreferences** | Keeps the user or admin logged in (`SessionManager`) |
| **AndroidX** | AppCompat, RecyclerView, ConstraintLayout |
| **Material Design 3** | Cards, buttons, input fields, and dialogs |
| **Gradle (Kotlin DSL)** | Builds and dependencies |
| **Android SDK** | Min API 24 (Android 7.0), target and compile API 37 |

---

## 📱 Android Components

| Component | Count | Where |
|---|---|---|
| **Activities** | 13 | Welcome, Login, Sign Up, Admin Login, Home, Restaurant List, Restaurant Details, Spin Wheel, Winner, Admin Dashboard, Manage Categories, Manage Restaurants, Restaurant Form |
| **DialogFragments** | 2 | `CategoryDialogFragment` (add or edit a category), `ConfirmDeleteDialogFragment` (confirm a delete) |
| **Started Service** | 1 | `SpinLogService` saves spin results and category selections on a background thread |
| **BroadcastReceiver** | 1 | `NetworkReceiver` listens for network changes and enables or disables the Google Maps buttons |
| **Explicit Intents** | | Navigation between activities (with Extras) and starting `SpinLogService` |
| **Implicit Intents** | | `ACTION_VIEW` to open Google Maps links |

---

## 🗄️ Database

One SQLite database (`dinepick.db`) with **6 tables**:

| Table | Stores |
|---|---|
| `users` | User accounts |
| `admins` | Admin account |
| `categories` | Food categories |
| `restaurants` | Restaurants, their details, and Google Maps links |
| `user_category_selection` | Categories chosen by users |
| `spin_wheel` | Spin results and their time |

Passwords are stored as **SHA-256 hashes**, never as plain text. The database is created with 4 categories and 12 restaurants.

---

## 🚀 How to Run

1. Clone the repository:
   ```bash
   git clone https://github.com/JoudF224/DinePick.git
   ```
2. Open the project in **Android Studio**.
3. Wait for **Gradle Sync** to finish.
4. Run the app ▶️ on an emulator or a device with **Android 7.0 (API 24) or higher**.

### 🔑 Admin Account
To open the admin side, tap the administrator icon on the Welcome screen and use:

| Username | Password |
|---|---|
| `admin` | `admin123` |

User accounts are created from the **Create Account** screen.

> **Note:** The data is saved on the device itself, so every emulator or phone has its own copy. An internet connection is only needed to open locations in Google Maps.

---

## 📂 Project Structure

```
app/src/main/java/com/example/dinepick/
├── Welcome, Login, SignUp, AdminLogin ............ Activities (sign in)
├── Home, RestaurantList, RestaurantDetails ....... Activities (browse)
├── SpinWheel, Winner, SpinWheelView .............. Spin wheel
├── AdminDashboard, ManageCategories,
│   ManageRestaurants, RestaurantForm ............. Activities (admin)
├── CategoryAdapter, RestaurantAdapter,
│   AdminCategoryAdapter, AdminRestaurantAdapter .. RecyclerView adapters
├── CategoryDialogFragment,
│   ConfirmDeleteDialogFragment ................... DialogFragments
├── SpinLogService ................................ Started service
├── NetworkReceiver ............................... BroadcastReceiver
├── DatabaseHelper ................................ SQLite database
├── SessionManager ................................ SharedPreferences session
└── Extras ........................................ Intent extra keys
```

---

## 👩‍💻 Team

| Member | Part |
|---|---|
| **Renad Al-Yami** | Welcome, Login, Sign Up, Admin Login, database, and session |
| **Joud Althagafi** | Home, Restaurant List, Restaurant Details, and Google Maps |
| **Retal Alharbi** | Admin Dashboard, Manage Categories, and category dialogs |
| **Maryam Abu Qurain** | Manage Restaurants, Restaurant Form, and SpinLogService |
| **Lina Bashamakh** | Spin Wheel and Winner |
