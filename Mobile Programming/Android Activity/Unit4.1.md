# **4.1 — The Activity Life Cycle**


## **1. What is the Activity Life Cycle?**

The **Activity Life Cycle** describes the different states an Android Activity goes through from its creation until its destruction.

Android manages these states by calling specific methods known as **Lifecycle Callback Methods**.

For example, imagine opening a mobile application:

1. Android creates the Activity.
2. The Activity becomes visible.
3. The Activity comes to the foreground.
4. You open another application.
5. You return to your application.
6. You close your application.

During these operations, Android invokes different lifecycle methods.

## **2. The seven Activity Lifecycle Methods**

Android provides seven commonly discussed lifecycle callback methods.

| Method        | Purpose                                                 |
| ------------- | ------------------------------------------------------- |
| `onCreate()`  | Initializes the Activity.                               |
| `onStart()`   | Activity becomes visible.                               |
| `onResume()`  | Activity enters the foreground and becomes interactive. |
| `onPause()`   | Activity loses foreground focus.                        |
| `onStop()`    | Activity is no longer visible.                          |
| `onRestart()` | Called when a stopped Activity is about to start again. |
| `onDestroy()` | Called before the Activity is destroyed.                |

Let's understand them individually.

### **2.1&#x20;**`onCreate()`

This is called when Android creates an Activity for the first time.

**Purpose:**

- Initialize Activity components.
- Load the XML layout.
- Initialize variables.
- Set up buttons and other UI elements.

Example:

```
@Override
protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);

    setContentView(R.layout.activity_main);

    Log.d("ACTIVITY_LIFECYCLE", "onCreate()");
}
```

Here:

- `super.onCreate()` calls the parent Activity implementation.
- `setContentView()` connects the Activity with its XML layout.
- `Log.d()` prints a debugging message in Logcat.

**Remember:** `onCreate()` is generally where we perform initial Activity setup.

### **2.2&#x20;**`onStart()`

This method is called after `onCreate()`.

**Purpose:** It makes the Activity visible to the user.

```
@Override
protected void onStart() {
    super.onStart();

    Log.d("ACTIVITY_LIFECYCLE", "onStart()");
}
```

At this stage, the Activity is visible, but it may not yet be ready for user interaction.

### **2.3&#x20;**`onResume()`

This method is called when the Activity enters the foreground and becomes ready for user interaction.

**Purpose:**

- Resume paused UI-related operations.
- Start operations that should run while the Activity is active.
- Allow the user to interact with the screen.

```
@Override
protected void onResume() {
    super.onResume();

    Log.d("ACTIVITY_LIFECYCLE", "onResume()");
}
```

For example, when a user opens a camera screen, the application may resume its camera preview here.



Important

An Activity in the resumed state is the active Activity the user can interact with.



### **2.4&#x20;**`onPause()`

This method is called when an Activity loses foreground focus.

For example:

- A dialog or another Activity partially covers it.
- The user switches to another application.

```
@Override
protected void onPause() {
    super.onPause();

    Log.d("ACTIVITY_LIFECYCLE", "onPause()");
}
```

**Purpose:**

- Pause animations.
- Pause operations that should not continue while the Activity is inactive.
- Commit small changes that should not be lost.

Important: `onPause()` does not necessarily mean the Activity is completely invisible.

### **2.5&#x20;**`onStop()`

This method is called when the Activity is no longer visible to the user.

For example, when another full-screen Activity covers it.

```
@Override
protected void onStop() {
    super.onStop();

    Log.d("ACTIVITY_LIFECYCLE", "onStop()");
}
```

**Purpose:**

- Release resources that are not needed while the Activity is invisible.
- Stop unnecessary background UI-related operations.
- Save appropriate application state.

### **2.6&#x20;**`onRestart()`

This method is called when a previously stopped Activity is about to start again.

For example:

1. Open your application.
2. Open another full-screen application.
3. Return to your original application.

The original Activity may execute:

```
@Override
protected void onRestart() {
    super.onRestart();

    Log.d("ACTIVITY_LIFECYCLE", "onRestart()");
}
```

After `onRestart()`, Android calls `onStart()` and then `onResume()` if the Activity proceeds to the foreground.

### **2.7&#x20;**`onDestroy()`

This method is called before an Activity is destroyed.

For example:

- The user presses Back and finishes the Activity.
- The application calls `finish()`.

```
@Override
protected void onDestroy() {
    super.onDestroy();

    Log.d("ACTIVITY_LIFECYCLE", "onDestroy()");
}
```

**Purpose:**

- Perform final cleanup.
- Release Activity-owned resources.
- Remove references that are no longer required.

Important: Android may kill an application's process when necessary without calling `onDestroy()`. Therefore, never depend on `onDestroy()` as your only method for saving important data.

## **3. Understanding the Activity Life Cycle Diagram**

The normal lifecycle flow is:

<img src="./Unit4_Images/Unit4.1_Fig1.PNG" alt="Unit4.1 Fig1"/>

**Important lifecycle transitions:**

- First launch: `onCreate()` → `onStart()` → `onResume()`.
- Activity loses focus and becomes invisible: `onPause()` → `onStop()`.
- Returning from stopped state: `onRestart()` → `onStart()` → `onResume()`.
- Finishing an Activity: usually `onPause()` → `onStop()` → `onDestroy()`.

The exact callbacks depend on what happens to the Activity. For example, an Activity can move from `onPause()` directly back to `onResume()` without reaching `onStop()`.

## **4. Practical Implementation in Android Studio**

Now let's implement all seven lifecycle methods in our project.

**Step 1:** Open `MainActivity.java`.

**Step 2:** Replace the existing class contents with the following code. Keep your existing `package` declaration at the top.

### **Complete Java code**

```

import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "ACTIVITY_LIFECYCLE";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "onCreate() called");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart() called");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume() called");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause() called");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop() called");
    }

    @Override
    protected void onRestart() {
        super.onRestart();
        Log.d(TAG, "onRestart() called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy() called");
    }
}

```

### **Understanding the code**

One important statement is:

```
private static final String TAG = "ACTIVITY_LIFECYCLE";
```

This defines a tag that helps us identify our lifecycle messages in Android Studio's Logcat.

For example:

```
Log.d(TAG, "onCreate() called");
```

Prints a debug message when `onCreate()` executes.

### **Step 3: Run and observe the application**

1. Run your application on an emulator or physical Android device.
2. Open **Logcat** in Android Studio.
3. Search for `ACTIVITY_LIFECYCLE`.


When you launch your application for the first time, you should see:

```
onCreate() called
onStart() called
onResume() called
```

Now let's perform some experiments.

### **Experiment A: Press the Home button**

Your application moves into the background.

Expected output:

```
onPause() called
onStop() called
```

### **Experiment B: Open your application again**

Expected output:

```
onRestart() called
onStart() called
onResume() called
```

Notice that `onCreate()` is not called again because the same Activity instance is returning.

### **Experiment C: Press the Back button**

If this finishes the Activity, you will generally see:

```
onPause() called
onStop() called
onDestroy() called
```

These experiments help you understand how Android manages Activity states.

## **5. Important differences for exams**

| Method        | Key difference                          |
| ------------- | --------------------------------------- |
| `onCreate()`  | Initializes the Activity.               |
| `onStart()`   | Makes the Activity visible.             |
| `onResume()`  | Makes it interactive.                   |
| `onPause()`   | Loses foreground focus.                 |
| `onStop()`    | Becomes completely invisible.           |
| `onRestart()` | Restarts a previously stopped Activity. |
| `onDestroy()` | Called before Activity destruction.     |

### **Important concept: Activity recreation**

Suppose you rotate your device from portrait to landscape.

Android may destroy the existing Activity and create a new instance to handle the configuration change.

The typical callback sequence is:

```
Old Activity:
onPause()
onStop()
onDestroy()

New Activity:
onCreate()
onStart()
onResume()
```

This is why Android provides `savedInstanceState` and other state-preservation mechanisms.

**Remember:** An Activity being destroyed does not always mean the user has permanently closed the application. Also, the Android system can kill a process without calling `onDestroy()`.



## **6. Best practices to remember**

1. Always call the parent implementation using `super` in overridden lifecycle callbacks.
2. Use `onCreate()` for initial Activity setup.
3. Use `onResume()` to resume foreground-related functionality.
4. Use `onPause()` for quick operations, such as pausing animations. Avoid lengthy database operations or network requests here.
5. Use `onStop()` to release resources that are unnecessary when the Activity is invisible.
6. Don't depend on `onDestroy()` to save important application data.
