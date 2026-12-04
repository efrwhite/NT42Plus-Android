# NT42Plus-Android

The home of the Nourish for 2 application.





\## Developer Setup

Developer: Hunter Clark

This project uses Git and GitHub for version control and collaboration.

My first contribution to this project.



## NT42 Dec 4 build: what's in it

Flow: **Splash → Welcome → Register / Login → Reminders**, then the bottom bar
**Profile | Reminders | Chat | Tips | Trivia**. NT+ is not part of this build.

Architecture: **UI → ViewModel → Repository → DAO → Room** (one database, `nt42_database`).

| Layer | Where |
|---|---|
| Screens | `com.example.n42.auth` (Register, Forgot password), `com.example.n42.study` (Reminders, Check-in, Tips, Chat, Trivia), `MainActivity.kt` (Splash, Welcome, Login), `ProfileScreen.kt`, `MainNavigationScreen.kt` |
| ViewModels | `ui/viewmodel/NT42ViewModels.kt` |
| Repository | `data/repository/NT42Repository.kt` (registerUser, loginUser, getProfile, getReminders, markVitaminTaken, completeCheckIn, getDeliveryInfo, getWeeklyTips, getChatChannels, getMessages, sendMessage, getTriviaQuestions, finishTrivia, …) |
| Room | `data/local/` — 14 entities (13 from the schema + `TriviaScore`), DAOs, `NT42Database` (version 2) |
| Demo content | `data/demo/DemoContent.kt` — the ONLY place temporary content lives (study week, chat channels, tips, trivia questions, check-in questions, delivery time). It is seeded into Room on first launch and every screen reads it back from Room. |

Notes for the team:
- **Passwords** are stored as a salted PBKDF2 hash (`passwordHash`, `passwordSalt` on `users`), never as plain text.
- **Login session** is kept in memory, so closing the app logs you out. Your account stays saved.
- **Delivery info** uses `reminders` rows with `reminderType = "delivery"`. The `appointments` table is kept but not used yet.
- **Trivia scores** needed a new `trivia_scores` table (score, total, completion time, user).
- **Database version 2** uses `fallbackToDestructiveMigration`, which wipes local demo data when the version changes. Fine for this prototype; replace it with real Migrations before real participant data exists.
- After editing `DemoContent.kt`, uninstall the app (or clear its storage) so the new content is seeded.
- Don't commit generated `.db` files.

### How to test (matches section 17 of the plan)
1. Uninstall any older copy, then Run. The splash shows, then Welcome with "Nourish for Two".
2. Register `androidtest@example.com` (password at least 8 characters) → "Account created" → Continue to Login.
3. Close the app fully, reopen, log in → lands on **Reminders**.
4. Weekly check-in: Question 1 of 2 → Next → Question 2 of 2 → Submit → "Weekly Check-In Complete"; the card then shows ✓ Completed.
5. Vitamin: Mark as Taken → "✓ Taken Today" (still there after reopening the app the same day).
6. Delivery: "Week 10 Delivery Info" with a date and time.
7. Profile shows your name and email. Chat: Education / Group Forum / Study Notes; send a message, reopen, it's still there.
8. Tips load; Trivia: 5 questions → Score X / 5, saved.
9. Automated: right-click `app/src/androidTest` → Run all tests (`NT42RepositoryTest`, `NT42DatabaseTest`, `NavigationTest`).
