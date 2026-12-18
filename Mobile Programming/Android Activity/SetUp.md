# Unit 4 — Android Activity


## Unit 4 Learning Roadmap

| Lesson | Topic                                         |
| ------ | --------------------------------------------- |
| 4.1    | [**The Activity Life Cycle**](Unit4.1.md)                      |
| 4.2    | Creating Multiple Activities                  |
| 4.3    | Declaring Activities in the Manifest          |
| 4.4    | Connecting Activities with Intents            |
| 4.5    | Passing Data Between Activities               |
| 4.6    | Getting a Result Back from a Child Activity   |
| 4.7    | Getting and Setting Data to/from Layout Files |

---

## 4.0 — Creating Our Android Project

<img src="./Unit4_Images/Setup_Fig1.PNG" width="500" alt="Setup Fig1"/>

<img src="./Unit4_Images/Setup_Fig2.PNG" width="500" alt="Setup Fig2"/>

### Step 1: Create a new project

1. Open **Android Studio**.
2. Click **New Project**.
3. Select **Empty Views Activity**.
   - Make sure you choose the Views-based template, not Jetpack Compose.
4. Click **Next**.

### Step 2: Configure the project

Use these settings:

Project Name

**Android Activity**

---

Language

(Java)

---

UI

XML Layout

---

Minimum SDK

API 23 or your course requirement

I'm correcting your spelling from `andriod activity` to `Android Activity` for the project name. If you intended the exact spelling, you can use that instead.

Click **Finish** and wait for Gradle Sync to complete.

### Step 3: Understand the initial project structure

You should see something similar to:

```
Android Activity
 └── app
     └── src
         └── main
             ├── java
             │   └── MainActivity.java
             ├── res
             │   └── layout
             │       └── activity_main.xml
             └── AndroidManifest.xml
```

| File                  | Purpose                                   |
| --------------------- | ----------------------------------------- |
| `MainActivity.java`   | Contains Activity logic                   |
| `activity_main.xml`   | Defines the Activity's UI                 |
| `AndroidManifest.xml` | Declares app components and configuration |

## What is an Activity?

An **Activity** is an Android application component that represents a screen with which a user can interact.

For example, a login screen, home screen, and profile screen may each be implemented as separate Activities.

---

