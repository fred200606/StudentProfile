# ProfileLab: AI Build Guide

Student Profile App (Android, Java, XML). This file holds the rules, the design prompt, the skills and the complete code, with all nine lab challenges already built in.

**To use it:** put this file in the project root and tell your AI agent:

> Read PROFILELAB.md from top to bottom, then build the app by following it. Do not skip files. Report anything that fails to build.

---

## 1. Role and goal

You are an Android developer helping a student finish a lab. Build a two-screen app:

- **MainActivity**: registration form (name, email, program, year level, interests, notifications, experience), a completion bar, and Save / Clear / Saved buttons. Save shows a spinner for 1.2 s, then stores the profile.
- **ProfileListActivity**: a RecyclerView of saved profiles, newest first, each with Delete, plus an empty state and a Back button.

Learning objectives the result must demonstrate:

1. Screens built with LinearLayout, ConstraintLayout and RecyclerView.
2. The nine basic view types, with events handled in Java.
3. Moving between two Activities with an Intent.
4. A dynamic list with a RecyclerView and adapter.
5. Animations with XML files and ViewPropertyAnimator.

## 2. Hard rules

- Java and XML Views only. No Kotlin source files, no Jetpack Compose.
- Project name `ProfileLab`, package `com.example.profilelab`, template **Empty Views Activity**, minimum SDK **API 24** or higher.
- If the package differs, change only the `package` lines.
- Keep these nine view types working:

| View | Where |
|---|---|
| TextView | Title, subtitle, labels, live values, list rows |
| Button | Save, Clear, Saved, Delete, Back |
| ImageView | Header avatar and every row |
| EditText | Name, email |
| CheckBox | Java, Kotlin, UI Design |
| RadioButton | Year 1, 2, 3 inside a RadioGroup |
| Switch (`SwitchCompat`) | Notifications |
| ProgressBar | Horizontal completion bar and spinning save wheel |
| SeekBar | Experience, 0 to 10 |

- ConstraintLayout is the root of both screens. LinearLayout holds form content, button bar and rows. RecyclerView holds the saved list.
- Do not rename view IDs. The Java code depends on them, and portrait and landscape must share them.
- No third-party UI libraries, downloaded fonts or image assets.
- No hardcoded user-facing text in layouts or Java.
- Never claim a test passed unless it was actually run. List untested items.

## 3. Design prompt

> **Design the app as a campus registrar's printed enrollment slip, not as a generic mobile app.**
>
> **Feel:** a two-colour print job. Flat, crisp, confident, a little mechanical. The form reads like a document being filled in and stamped.
>
> **Palette (use only these):**
> - Paper `#EDEFEA` (screen background, cool off-white)
> - Sheet `#FFFFFF` (inputs and rows)
> - Ink `#14211D` (text, borders, shadows)
> - Muted `#5C6A65` (secondary text)
> - Signal `#F0542B` (vermilion: primary button, focus, progress, stamp)
> - Highlight `#D8F25A` (selected choices only)
>
> **Type:** built-in fonts only. `sans-serif-condensed` bold, uppercase, for headings and buttons. `monospace` for section numbers, labels and data.
>
> **Shape:** square corners. 2dp ink borders. Buttons have a solid 4dp offset shadow with no blur.
>
> **Structure:** numbered sections (01 Identity, 02 Studies, 03 Interests, 04 Preferences) separated by 2dp rules. The subtitle previews the student's name live. The completion bar is split into four blocks, one per 25%.
>
> **Signature moment:** after saving, a "FILED" stamp bounces onto the screen and fades.
>
> **Do not use:** purple or indigo gradients, glassmorphism, neon on dark, large rounded cards, soft drop shadows, pill buttons, emoji as icons, cream with serif and terracotta, or default Material purple.
>
> **Usability:** touch targets at least 48dp, text contrast at least 4.5:1, every input labelled, selection shown by a fill change and a border, nothing hidden behind system bars or the keyboard.

Note: this design deliberately replaces the blue look in the handout pictures. If your instructor grades on matching those pictures, ask first.

## 4. Skills

Run these in order. Finish each "Done when" before moving on.

### Skill 1: Project setup
1. File → New → New Project → **Empty Views Activity** → Name `ProfileLab`, Language **Java**, Minimum SDK **API 24**.
2. Add RecyclerView to the app build file, then **Sync Now**. Use a newer version if Android Studio suggests it.
   - Kotlin DSL: `implementation("androidx.recyclerview:recyclerview:1.3.2")`
   - Groovy: `implementation 'androidx.recyclerview:recyclerview:1.3.2'`
3. Confirm AppCompat and ConstraintLayout are in the same dependencies block.
4. **Delete `res/values-night/themes.xml`.** It overrides the theme in dark mode.

**Done when:** Gradle sync succeeds.

### Skill 2: Resources and design system
Create the files in section 5, parts A and B. Right-click the folder → New. For `anim`, first create an Android Resource Directory with type `anim`.

**Done when:** no missing colour, string, drawable or style references.

### Skill 3: Layouts
Create part C. Portrait and landscape reuse the same `part_*.xml` files so IDs cannot drift apart.

**Done when:** both previews render.

### Skill 4: Data and persistence
Create `Profile.java` and `ProfileStore.java`. Profiles are saved as JSON in SharedPreferences. Both Activities call `ProfileStore.init(this)` because Android may reopen either one first.

**Done when:** profiles survive force-stopping the app.

### Skill 5: Behaviour
Create the remaining Java files and edit the manifest.

**Done when:** the project builds with no errors.

### Skill 6: Verify
Run every test in section 7 on an emulator or device. Run **Code → Inspect Code** and fix lint warnings that come from this project's files.

**Done when:** every test is marked pass, fail or not run.

### Skill 7: Debugging
| Symptom | Check |
|---|---|
| `R.anim.*` not found | All animation files exist in `res/anim` |
| Buttons look purple or lose borders | `themes.xml` parent is AppCompat; `values-night` theme deleted |
| Crash on opening the list | ProfileListActivity is registered in the manifest |
| `ClassCastException` | View type in the XML matches the Java field |
| `R` is red | Read the first XML error in Build output, then sync |

---

## 5. Files

Paths are relative to `app/src/main/`.

### A. Values

#### `res/values/colors.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <color name="paper">#EDEFEA</color>
    <color name="sheet">#FFFFFF</color>
    <color name="ink">#14211D</color>
    <color name="muted">#5C6A65</color>
    <color name="signal">#F0542B</color>
    <color name="highlight">#D8F25A</color>
</resources>
```

#### `res/values/strings.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">ProfileLab</string>
    <string name="title_form">Student Profile</string>
    <string name="subtitle_form">Fill in the form below</string>
    <string name="cd_avatar">Profile avatar</string>

    <string name="section_identity">01 / Identity</string>
    <string name="section_studies">02 / Studies</string>
    <string name="section_interests">03 / Interests</string>
    <string name="section_preferences">04 / Preferences</string>

    <string name="label_name">Full name</string>
    <string name="hint_name">e.g. Juan Dela Cruz</string>
    <string name="label_email">Email</string>
    <string name="hint_email">name@example.com</string>
    <string name="label_program">Program</string>
    <string name="label_level">Year level</string>
    <string name="year_1">Year 1</string>
    <string name="year_2">Year 2</string>
    <string name="year_3">Year 3</string>
    <string name="interest_java">Java</string>
    <string name="interest_kotlin">Kotlin</string>
    <string name="interest_ui">UI Design</string>
    <string name="notifications_on">Notifications: ON</string>
    <string name="notifications_off">Notifications: OFF</string>
    <string name="label_experience">Experience level</string>
    <string name="experience_value">%1$d / 10</string>
    <string name="completion_value">Form completion: %1$d%%</string>

    <string name="btn_save">Save</string>
    <string name="btn_clear">Clear</string>
    <string name="btn_saved">Saved</string>
    <string name="btn_delete">Delete</string>
    <string name="btn_back">Back to form</string>

    <string name="error_name">Name is required</string>
    <string name="error_email">Enter a valid email</string>
    <string name="error_level">Please choose a year level</string>
    <string name="error_interest">Pick at least one interest</string>
    <string name="toast_saved">Profile saved!</string>
    <string name="stamp_filed">FILED</string>

    <string name="title_list">Saved Profiles</string>
    <string name="empty_list">No profiles saved yet.</string>
    <string name="item_details">%1$s | %2$s | Experience %3$d/10 | Notifications %4$s</string>
    <string name="item_interests">Interests: %1$s</string>
    <string name="state_on">on</string>
    <string name="state_off">off</string>
    <string name="toast_profile">%1$s, %2$s\n%3$s, %4$s, %5$d/10, alerts %6$s, %7$s</string>

    <string-array name="programs">
        <item>BSIT</item>
        <item>BSCS</item>
        <item>BSIS</item>
        <item>BSCpE</item>
    </string-array>
</resources>
```

#### `res/values/themes.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.ProfileLab" parent="Theme.AppCompat.Light.NoActionBar">
        <item name="colorPrimary">@color/ink</item>
        <item name="colorAccent">@color/signal</item>
        <item name="colorControlActivated">@color/signal</item>
        <item name="android:windowBackground">@color/paper</item>
        <item name="android:textColorPrimary">@color/ink</item>
        <item name="android:textColorSecondary">@color/muted</item>
        <item name="android:statusBarColor">@color/paper</item>
        <item name="android:windowLightStatusBar">true</item>
    </style>

    <style name="Heading">
        <item name="android:fontFamily">sans-serif-condensed</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textAllCaps">true</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">28sp</item>
    </style>

    <style name="Section">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">20dp</item>
        <item name="android:fontFamily">monospace</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textAllCaps">true</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">16sp</item>
    </style>

    <style name="Rule">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">2dp</item>
        <item name="android:layout_marginTop">4dp</item>
        <item name="android:background">@color/ink</item>
    </style>

    <style name="Label">
        <item name="android:layout_width">wrap_content</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:layout_marginTop">12dp</item>
        <item name="android:layout_marginBottom">4dp</item>
        <item name="android:fontFamily">monospace</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">13sp</item>
    </style>

    <style name="Field">
        <item name="android:layout_width">match_parent</item>
        <item name="android:layout_height">wrap_content</item>
        <item name="android:minHeight">52dp</item>
        <item name="android:background">@drawable/bg_field</item>
        <item name="android:paddingStart">12dp</item>
        <item name="android:paddingEnd">12dp</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textColorHint">@color/muted</item>
    </style>

    <style name="Choice">
        <item name="android:button">@null</item>
        <item name="android:background">@drawable/bg_choice</item>
        <item name="android:gravity">center</item>
        <item name="android:minHeight">48dp</item>
        <item name="android:padding">8dp</item>
        <item name="android:fontFamily">monospace</item>
        <item name="android:textColor">@color/ink</item>
    </style>

    <style name="SlipButton">
        <item name="android:background">@drawable/bg_button</item>
        <item name="android:stateListAnimator">@null</item>
        <item name="android:minHeight">52dp</item>
        <item name="android:paddingBottom">4dp</item>
        <item name="android:paddingEnd">4dp</item>
        <item name="android:fontFamily">sans-serif-condensed</item>
        <item name="android:textStyle">bold</item>
        <item name="android:textAllCaps">true</item>
        <item name="android:textColor">@color/ink</item>
        <item name="android:textSize">16sp</item>
    </style>

    <style name="SlipButton.Primary">
        <item name="android:background">@drawable/bg_button_primary</item>
    </style>
</resources>
```
The primary button uses ink text on vermilion, which keeps contrast above 4.5:1.

### B. Drawables and animations

#### `res/drawable/ic_profile.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="96dp"
    android:height="96dp"
    android:tint="#14211D"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#FF000000"
        android:pathData="M12,12c2.21,0 4,-1.79 4,-4s-1.79,-4 -4,-4 -4,1.79 -4,4 1.79,4 4,4zM12,14c-2.67,0 -8,1.34 -8,4v2h16v-2c0,-2.66 -5.33,-4 -8,-4z" />
</vector>
```

#### `res/drawable/ic_chevron.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path android:fillColor="#14211D" android:pathData="M7,10l5,5 5,-5z" />
</vector>
```

#### `res/drawable/bg_box.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/sheet" />
    <stroke android:width="2dp" android:color="@color/ink" />
</shape>
```

#### `res/drawable/bg_field.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_focused="true">
        <shape>
            <solid android:color="@color/sheet" />
            <stroke android:width="3dp" android:color="@color/signal" />
        </shape>
    </item>
    <item android:drawable="@drawable/bg_box" />
</selector>
```

#### `res/drawable/bg_spinner.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:drawable="@drawable/bg_box" />
    <item
        android:width="24dp"
        android:height="24dp"
        android:drawable="@drawable/ic_chevron"
        android:gravity="end|center_vertical"
        android:right="8dp" />
</layer-list>
```

#### `res/drawable/bg_choice.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<selector xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:state_checked="true">
        <shape>
            <solid android:color="@color/highlight" />
            <stroke android:width="3dp" android:color="@color/ink" />
        </shape>
    </item>
    <item>
        <shape>
            <solid android:color="@color/sheet" />
            <stroke android:width="1dp" android:color="@color/ink" />
        </shape>
    </item>
</selector>
```

#### `res/drawable/bg_button.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:left="4dp" android:top="4dp">
        <shape><solid android:color="@color/ink" /></shape>
    </item>
    <item android:right="4dp" android:bottom="4dp" android:drawable="@drawable/bg_box" />
</layer-list>
```

#### `res/drawable/bg_button_primary.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:left="4dp" android:top="4dp">
        <shape><solid android:color="@color/ink" /></shape>
    </item>
    <item android:right="4dp" android:bottom="4dp">
        <shape>
            <solid android:color="@color/signal" />
            <stroke android:width="2dp" android:color="@color/ink" />
        </shape>
    </item>
</layer-list>
```

#### `res/drawable/bg_progress.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layer-list xmlns:android="http://schemas.android.com/apk/res/android">
    <item android:id="@android:id/background" android:drawable="@drawable/bg_box" />
    <item android:id="@android:id/progress">
        <clip>
            <shape>
                <solid android:color="@color/signal" />
                <stroke android:width="2dp" android:color="@color/ink" />
            </shape>
        </clip>
    </item>
</layer-list>
```

#### `res/drawable/thumb_square.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <size android:width="20dp" android:height="28dp" />
    <solid android:color="@color/highlight" />
    <stroke android:width="2dp" android:color="@color/ink" />
</shape>
```

#### `res/drawable/bg_stamp.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<shape xmlns:android="http://schemas.android.com/apk/res/android">
    <solid android:color="@color/sheet" />
    <stroke android:width="6dp" android:color="@color/signal" />
</shape>
```

#### `res/anim/fade_in.xml` (Challenge 7: faster, decelerating)
```xml
<?xml version="1.0" encoding="utf-8"?>
<alpha xmlns:android="http://schemas.android.com/apk/res/android"
    android:duration="450"
    android:interpolator="@android:anim/decelerate_interpolator"
    android:fromAlpha="0.0"
    android:toAlpha="1.0" />
```

#### `res/anim/cycle_5.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<cycleInterpolator xmlns:android="http://schemas.android.com/apk/res/android"
    android:cycles="5" />
```

#### `res/anim/shake.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<translate xmlns:android="http://schemas.android.com/apk/res/android"
    android:duration="400"
    android:fromXDelta="0"
    android:interpolator="@anim/cycle_5"
    android:toXDelta="16" />
```

#### `res/anim/item_slide_in.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<set xmlns:android="http://schemas.android.com/apk/res/android"
    android:duration="380"
    android:shareInterpolator="false">
    <translate
        android:interpolator="@android:anim/overshoot_interpolator"
        android:fromYDelta="30%"
        android:toYDelta="0" />
    <alpha
        android:interpolator="@android:anim/accelerate_interpolator"
        android:fromAlpha="0.0"
        android:toAlpha="1.0" />
</set>
```

#### `res/anim/layout_anim_list.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<layoutAnimation xmlns:android="http://schemas.android.com/apk/res/android"
    android:animation="@anim/item_slide_in"
    android:animationOrder="normal"
    android:delay="15%" />
```

**Challenge 7 notes.** Expected character of each curve. Try them yourself and record what you actually see.

| Interpolator | Behaviour | Used for |
|---|---|---|
| decelerate | Starts fast, settles gently | Screen fade |
| accelerate | Starts slow, speeds up | Row fade |
| overshoot | Passes the target, comes back | Row slide, avatar spin |
| bounce | Bounces at the end | FILED stamp |
| cycle | Repeats back and forth | Error shake |

### C. Layouts

#### `res/layout/part_header.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:gravity="center_vertical"
    android:orientation="horizontal"
    android:padding="16dp">

    <ImageView
        android:id="@+id/imgAvatar"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:background="@drawable/bg_box"
        android:contentDescription="@string/cd_avatar"
        android:padding="6dp"
        android:scaleType="centerCrop"
        android:src="@drawable/ic_profile" />

    <LinearLayout
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_marginStart="12dp"
        android:layout_weight="1"
        android:orientation="vertical">

        <TextView
            android:id="@+id/tvTitle"
            style="@style/Heading"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:text="@string/title_form" />

        <TextView
            android:id="@+id/tvSubtitle"
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:ellipsize="end"
            android:fontFamily="monospace"
            android:maxLines="1"
            android:text="@string/subtitle_form"
            android:textSize="13sp" />
    </LinearLayout>
</LinearLayout>
```

#### `res/layout/part_identity.xml` (sections 01 and 02)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical">

    <TextView style="@style/Section" android:text="@string/section_identity" />
    <View style="@style/Rule" />

    <TextView style="@style/Label" android:labelFor="@+id/etName" android:text="@string/label_name" />
    <EditText
        android:id="@+id/etName"
        style="@style/Field"
        android:hint="@string/hint_name"
        android:importantForAutofill="no"
        android:inputType="textPersonName|textCapWords" />

    <TextView style="@style/Label" android:labelFor="@+id/etEmail" android:text="@string/label_email" />
    <EditText
        android:id="@+id/etEmail"
        style="@style/Field"
        android:hint="@string/hint_email"
        android:importantForAutofill="no"
        android:inputType="textEmailAddress" />

    <TextView style="@style/Section" android:text="@string/section_studies" />
    <View style="@style/Rule" />

    <TextView style="@style/Label" android:labelFor="@+id/spProgram" android:text="@string/label_program" />
    <Spinner
        android:id="@+id/spProgram"
        android:layout_width="match_parent"
        android:layout_height="52dp"
        android:background="@drawable/bg_spinner" />

    <TextView style="@style/Label" android:text="@string/label_level" />
    <RadioGroup
        android:id="@+id/rgLevel"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:orientation="horizontal">

        <RadioButton
            android:id="@+id/rbYear1"
            style="@style/Choice"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="@string/year_1" />

        <RadioButton
            android:id="@+id/rbYear2"
            style="@style/Choice"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/year_2" />

        <RadioButton
            android:id="@+id/rbYear3"
            style="@style/Choice"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/year_3" />
    </RadioGroup>
</LinearLayout>
```

#### `res/layout/part_options.xml` (sections 03 and 04)
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical">

    <TextView style="@style/Section" android:text="@string/section_interests" />
    <View style="@style/Rule" />

    <CheckBox
        android:id="@+id/cbJava"
        style="@style/Choice"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/interest_java" />

    <CheckBox
        android:id="@+id/cbKotlin"
        style="@style/Choice"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/interest_kotlin" />

    <CheckBox
        android:id="@+id/cbUi"
        style="@style/Choice"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:text="@string/interest_ui" />

    <TextView style="@style/Section" android:text="@string/section_preferences" />
    <View style="@style/Rule" />

    <androidx.appcompat.widget.SwitchCompat
        android:id="@+id/swNotify"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:layout_marginTop="8dp"
        android:fontFamily="monospace"
        android:minHeight="48dp"
        android:text="@string/notifications_off"
        android:textColor="@color/ink"
        app:thumbTint="@color/ink"
        app:trackTint="@color/signal" />

    <TextView style="@style/Label" android:labelFor="@+id/sbExperience" android:text="@string/label_experience" />
    <SeekBar
        android:id="@+id/sbExperience"
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:max="10"
        android:maxHeight="12dp"
        android:minHeight="12dp"
        android:paddingTop="18dp"
        android:paddingBottom="18dp"
        android:progress="0"
        android:progressDrawable="@drawable/bg_progress"
        android:splitTrack="false"
        android:thumb="@drawable/thumb_square" />

    <TextView
        android:id="@+id/tvExperienceValue"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="monospace"
        android:textColor="@color/ink" />
</LinearLayout>
```

#### `res/layout/part_bottom_bar.xml`
The three thin Views split the bar into four 25% blocks.
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:orientation="vertical"
    android:padding="12dp">

    <TextView
        android:id="@+id/tvCompletion"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="monospace"
        android:textColor="@color/ink" />

    <FrameLayout
        android:layout_width="match_parent"
        android:layout_height="16dp"
        android:layout_marginTop="4dp"
        android:layout_marginBottom="8dp">

        <ProgressBar
            android:id="@+id/progressCompletion"
            style="?android:attr/progressBarStyleHorizontal"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:max="100"
            android:progress="0"
            android:progressDrawable="@drawable/bg_progress" />

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:importantForAccessibility="noHideDescendants"
            android:orientation="horizontal">

            <View android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
            <View android:layout_width="2dp" android:layout_height="match_parent" android:background="@color/ink" />
            <View android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
            <View android:layout_width="2dp" android:layout_height="match_parent" android:background="@color/ink" />
            <View android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
            <View android:layout_width="2dp" android:layout_height="match_parent" android:background="@color/ink" />
            <View android:layout_width="0dp" android:layout_height="match_parent" android:layout_weight="1" />
        </LinearLayout>
    </FrameLayout>

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:baselineAligned="false"
        android:orientation="horizontal">

        <Button
            android:id="@+id/btnSave"
            style="@style/SlipButton.Primary"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_weight="1"
            android:text="@string/btn_save" />

        <Button
            android:id="@+id/btnClear"
            style="@style/SlipButton"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/btn_clear" />

        <Button
            android:id="@+id/btnViewList"
            style="@style/SlipButton"
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:layout_weight="1"
            android:text="@string/btn_saved" />
    </LinearLayout>
</LinearLayout>
```

#### `res/layout/part_overlay.xml` (save spinner and stamp)
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="wrap_content"
    android:layout_height="wrap_content">

    <ProgressBar
        android:id="@+id/progressSaving"
        android:layout_width="64dp"
        android:layout_height="64dp"
        android:layout_gravity="center"
        android:elevation="8dp"
        android:indeterminateTint="@color/signal"
        android:visibility="gone" />

    <TextView
        android:id="@+id/tvStamp"
        style="@style/Heading"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:layout_gravity="center"
        android:background="@drawable/bg_stamp"
        android:elevation="8dp"
        android:paddingStart="28dp"
        android:paddingTop="12dp"
        android:paddingEnd="28dp"
        android:paddingBottom="12dp"
        android:rotation="-8"
        android:text="@string/stamp_filed"
        android:textColor="@color/signal"
        android:textSize="48sp"
        android:visibility="gone" />
</FrameLayout>
```

#### `res/layout/activity_main.xml` (portrait)
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <include
        android:id="@+id/header"
        layout="@layout/part_header"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <ScrollView
        android:id="@+id/scrollForm"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toTopOf="@+id/bottomBar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/header">

        <LinearLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:orientation="vertical"
            android:paddingStart="16dp"
            android:paddingEnd="16dp"
            android:paddingBottom="16dp">

            <include layout="@layout/part_identity" />
            <include layout="@layout/part_options" />
        </LinearLayout>
    </ScrollView>

    <include
        android:id="@+id/bottomBar"
        layout="@layout/part_bottom_bar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

    <include
        layout="@layout/part_overlay"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

#### `res/layout-land/activity_main.xml` (Challenge 6: two columns)
The header scrolls with the form so short screens keep enough room.
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ScrollView
        android:id="@+id/scrollForm"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toTopOf="@+id/bottomBar"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent">

        <androidx.constraintlayout.widget.ConstraintLayout
            android:layout_width="match_parent"
            android:layout_height="wrap_content"
            android:paddingBottom="12dp">

            <include
                android:id="@+id/header"
                layout="@layout/part_header"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toTopOf="parent" />

            <include
                android:id="@+id/columnLeft"
                layout="@layout/part_identity"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="16dp"
                android:layout_marginEnd="12dp"
                app:layout_constraintEnd_toStartOf="@+id/columnRight"
                app:layout_constraintStart_toStartOf="parent"
                app:layout_constraintTop_toBottomOf="@id/header" />

            <include
                android:id="@+id/columnRight"
                layout="@layout/part_options"
                android:layout_width="0dp"
                android:layout_height="wrap_content"
                android:layout_marginStart="12dp"
                android:layout_marginEnd="16dp"
                app:layout_constraintEnd_toEndOf="parent"
                app:layout_constraintStart_toEndOf="@id/columnLeft"
                app:layout_constraintTop_toBottomOf="@id/header" />
        </androidx.constraintlayout.widget.ConstraintLayout>
    </ScrollView>

    <include
        android:id="@+id/bottomBar"
        layout="@layout/part_bottom_bar"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />

    <include
        layout="@layout/part_overlay"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

#### `res/layout/activity_profile_list.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<androidx.constraintlayout.widget.ConstraintLayout
    xmlns:android="http://schemas.android.com/apk/res/android"
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:id="@+id/root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <TextView
        android:id="@+id/tvListTitle"
        style="@style/Heading"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:padding="16dp"
        android:text="@string/title_list"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toTopOf="parent" />

    <androidx.recyclerview.widget.RecyclerView
        android:id="@+id/rvProfiles"
        android:layout_width="0dp"
        android:layout_height="0dp"
        app:layout_constraintBottom_toTopOf="@+id/btnBack"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent"
        app:layout_constraintTop_toBottomOf="@id/tvListTitle" />

    <TextView
        android:id="@+id/tvEmpty"
        android:layout_width="wrap_content"
        android:layout_height="wrap_content"
        android:fontFamily="monospace"
        android:text="@string/empty_list"
        android:visibility="gone"
        app:layout_constraintBottom_toBottomOf="@id/rvProfiles"
        app:layout_constraintEnd_toEndOf="@id/rvProfiles"
        app:layout_constraintStart_toStartOf="@id/rvProfiles"
        app:layout_constraintTop_toTopOf="@id/rvProfiles" />

    <Button
        android:id="@+id/btnBack"
        style="@style/SlipButton.Primary"
        android:layout_width="0dp"
        android:layout_height="wrap_content"
        android:layout_margin="12dp"
        android:text="@string/btn_back"
        app:layout_constraintBottom_toBottomOf="parent"
        app:layout_constraintEnd_toEndOf="parent"
        app:layout_constraintStart_toStartOf="parent" />
</androidx.constraintlayout.widget.ConstraintLayout>
```

#### `res/layout/item_profile.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<LinearLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:foreground="?android:attr/selectableItemBackground"
    android:orientation="vertical"
    android:paddingStart="12dp"
    android:paddingTop="6dp"
    android:paddingEnd="12dp"
    android:paddingBottom="6dp">

    <LinearLayout
        android:layout_width="match_parent"
        android:layout_height="wrap_content"
        android:background="@drawable/bg_box"
        android:gravity="center_vertical"
        android:orientation="horizontal"
        android:padding="12dp">

        <ImageView
            android:layout_width="48dp"
            android:layout_height="48dp"
            android:contentDescription="@string/cd_avatar"
            android:scaleType="fitCenter"
            android:src="@drawable/ic_profile" />

        <LinearLayout
            android:layout_width="0dp"
            android:layout_height="wrap_content"
            android:layout_marginStart="12dp"
            android:layout_weight="1"
            android:orientation="vertical">

            <TextView
                android:id="@+id/tvItemName"
                style="@style/Heading"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="18sp" />

            <TextView
                android:id="@+id/tvItemEmail"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:fontFamily="monospace" />

            <TextView
                android:id="@+id/tvItemDetails"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="13sp" />

            <TextView
                android:id="@+id/tvItemInterests"
                android:layout_width="wrap_content"
                android:layout_height="wrap_content"
                android:textSize="13sp" />
        </LinearLayout>

        <Button
            android:id="@+id/btnDelete"
            style="@style/SlipButton"
            android:layout_width="wrap_content"
            android:layout_height="wrap_content"
            android:layout_marginStart="8dp"
            android:minWidth="72dp"
            android:text="@string/btn_delete"
            android:textSize="13sp" />
    </LinearLayout>
</LinearLayout>
```
The border around each row replaces the handout's divider line.

### D. Java (`java/com/example/profilelab/`)

#### `java/com/example/profilelab/Profile.java`
```java
package com.example.profilelab;

public class Profile {
    private final String name;
    private final String email;
    private final String program;
    private final String level;
    private final String interests;
    private final boolean notifications;
    private final int experience;

    public Profile(String name, String email, String program, String level,
                   String interests, boolean notifications, int experience) {
        this.name = name;
        this.email = email;
        this.program = program;
        this.level = level;
        this.interests = interests;
        this.notifications = notifications;
        this.experience = experience;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getProgram() { return program; }
    public String getLevel() { return level; }
    public String getInterests() { return interests; }
    public boolean isNotifications() { return notifications; }
    public int getExperience() { return experience; }
}
```

#### `java/com/example/profilelab/ProfileStore.java` (Challenge 5)
```java
package com.example.profilelab;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class ProfileStore {
    private static final String FILE = "profiles";
    private static final String KEY = "list";
    private static final List<Profile> PROFILES = new ArrayList<>();
    private static SharedPreferences prefs;

    private ProfileStore() { }

    /** Loads saved profiles once per app process. */
    public static void init(Context context) {
        if (prefs != null) return;
        prefs = context.getApplicationContext()
                .getSharedPreferences(FILE, Context.MODE_PRIVATE);
        try {
            JSONArray array = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject o = array.getJSONObject(i);
                PROFILES.add(new Profile(
                        o.optString("name"), o.optString("email"),
                        o.optString("program"), o.optString("level"),
                        o.optString("interests"), o.optBoolean("notifications"),
                        o.optInt("experience")));
            }
        } catch (JSONException e) {
            PROFILES.clear();
        }
    }

    public static List<Profile> getAll() {
        return PROFILES;
    }

    public static void add(Profile profile) {
        PROFILES.add(0, profile); // newest first
        persist();
    }

    public static void remove(int position) {
        PROFILES.remove(position);
        persist();
    }

    private static void persist() {
        JSONArray array = new JSONArray();
        try {
            for (Profile p : PROFILES) {
                array.put(new JSONObject()
                        .put("name", p.getName())
                        .put("email", p.getEmail())
                        .put("program", p.getProgram())
                        .put("level", p.getLevel())
                        .put("interests", p.getInterests())
                        .put("notifications", p.isNotifications())
                        .put("experience", p.getExperience()));
            }
        } catch (JSONException e) {
            return;
        }
        prefs.edit().putString(KEY, array.toString()).apply();
    }
}
```

#### `java/com/example/profilelab/UiUtils.java` (Challenge 8)
```java
package com.example.profilelab;

import android.annotation.SuppressLint;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

final class UiUtils {
    private UiUtils() { }

    /** Shrinks a button while it is pressed. The normal click still fires. */
    @SuppressLint("ClickableViewAccessibility")
    static void pressEffect(View view) {
        view.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).start();
            } else if (action == MotionEvent.ACTION_UP
                    || action == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
            }
            return false;
        });
    }

    /** Keeps content clear of the status bar, navigation bar and keyboard. */
    static void applyInsets(View root) {
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout()
                    | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
    }
}
```

#### `java/com/example/profilelab/ProfileAdapter.java` (Challenge 3)
```java
package com.example.profilelab;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ProfileAdapter extends RecyclerView.Adapter<ProfileAdapter.ProfileViewHolder> {

    public interface OnDeleteClickListener {
        void onDelete(int position);
    }

    public interface OnRowClickListener {
        void onRowClick(Profile profile);
    }

    private final List<Profile> items;
    private final OnDeleteClickListener deleteListener;
    private final OnRowClickListener rowListener;

    public ProfileAdapter(List<Profile> items, OnDeleteClickListener deleteListener,
                          OnRowClickListener rowListener) {
        this.items = items;
        this.deleteListener = deleteListener;
        this.rowListener = rowListener;
    }

    @NonNull
    @Override
    public ProfileViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_profile, parent, false);
        return new ProfileViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProfileViewHolder holder, int position) {
        Profile p = items.get(position);
        Context context = holder.itemView.getContext();

        holder.tvName.setText(p.getName());
        holder.tvEmail.setText(p.getEmail());
        holder.tvDetails.setText(context.getString(R.string.item_details,
                p.getProgram(), p.getLevel(), p.getExperience(),
                context.getString(p.isNotifications()
                        ? R.string.state_on : R.string.state_off)));
        holder.tvInterests.setText(context.getString(R.string.item_interests, p.getInterests()));

        holder.itemView.setOnClickListener(v -> rowListener.onRowClick(p));
        holder.btnDelete.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION) {
                deleteListener.onDelete(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ProfileViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName, tvEmail, tvDetails, tvInterests;
        final Button btnDelete;

        ProfileViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvEmail = itemView.findViewById(R.id.tvItemEmail);
            tvDetails = itemView.findViewById(R.id.tvItemDetails);
            tvInterests = itemView.findViewById(R.id.tvItemInterests);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            UiUtils.pressEffect(btnDelete);
        }
    }
}
```

#### `java/com/example/profilelab/ProfileListActivity.java`
```java
package com.example.profilelab;

import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ProfileListActivity extends AppCompatActivity {
    private ProfileAdapter adapter;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_list);
        ProfileStore.init(this);
        UiUtils.applyInsets(findViewById(R.id.root));

        tvEmpty = findViewById(R.id.tvEmpty);
        RecyclerView rv = findViewById(R.id.rvProfiles);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProfileAdapter(ProfileStore.getAll(), position -> {
            ProfileStore.remove(position);
            adapter.notifyItemRemoved(position);
            updateEmptyState();
        }, this::showProfile);
        rv.setAdapter(adapter);

        // Rows slide in one after another when the list opens
        rv.setLayoutAnimation(
                AnimationUtils.loadLayoutAnimation(this, R.anim.layout_anim_list));

        View back = findViewById(R.id.btnBack);
        back.setOnClickListener(v -> finish());
        UiUtils.pressEffect(back);
        updateEmptyState();
    }

    private void showProfile(Profile p) {
        String notify = getString(p.isNotifications() ? R.string.state_on : R.string.state_off);
        String text = getString(R.string.toast_profile, p.getName(), p.getEmail(),
                p.getProgram(), p.getLevel(), p.getExperience(), notify, p.getInterests());
        Toast.makeText(this, text, Toast.LENGTH_LONG).show();
    }

    private void updateEmptyState() {
        tvEmpty.setVisibility(ProfileStore.getAll().isEmpty() ? View.VISIBLE : View.GONE);
    }
}
```
Android 12 and later limit a text Toast to two lines, so long profiles may be cut off. The challenge asks for a Toast; use an AlertDialog if you need every field visible.

#### `java/com/example/profilelab/MainActivity.java`
```java
package com.example.profilelab;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.view.animation.BounceInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private static final String STATE_NAME = "name";
    private static final String STATE_EMAIL = "email";
    private static final String STATE_PROGRAM = "program";
    private static final String STATE_LEVEL = "level";
    private static final String STATE_JAVA = "java";
    private static final String STATE_KOTLIN = "kotlin";
    private static final String STATE_UI = "ui";
    private static final String STATE_NOTIFY = "notify";
    private static final String STATE_EXPERIENCE = "experience";
    private static final String STATE_SAVING = "saving";

    private ImageView imgAvatar;
    private EditText etName, etEmail;
    private Spinner spProgram;
    private RadioGroup rgLevel;
    private CheckBox cbJava, cbKotlin, cbUi;
    private SwitchCompat swNotify;
    private SeekBar sbExperience;
    private TextView tvSubtitle, tvExperienceValue, tvCompletion, tvStamp;
    private ProgressBar progressCompletion, progressSaving;
    private Button btnSave, btnClear, btnViewList;
    private boolean saving;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ProfileStore.init(this);
        UiUtils.applyInsets(findViewById(R.id.root));

        bindViews();
        setupProgramSpinner();
        setupListeners();
        tvExperienceValue.setText(getString(R.string.experience_value, 0));
        updateCompletion();

        // Fade in on first open only, not on every rotation
        if (savedInstanceState == null) {
            playAnim(imgAvatar, R.anim.fade_in);
            playAnim(findViewById(R.id.scrollForm), R.anim.fade_in);
        }
    }

    private void bindViews() {
        imgAvatar = findViewById(R.id.imgAvatar);
        tvSubtitle = findViewById(R.id.tvSubtitle);
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        spProgram = findViewById(R.id.spProgram);
        rgLevel = findViewById(R.id.rgLevel);
        cbJava = findViewById(R.id.cbJava);
        cbKotlin = findViewById(R.id.cbKotlin);
        cbUi = findViewById(R.id.cbUi);
        swNotify = findViewById(R.id.swNotify);
        sbExperience = findViewById(R.id.sbExperience);
        tvExperienceValue = findViewById(R.id.tvExperienceValue);
        tvCompletion = findViewById(R.id.tvCompletion);
        progressCompletion = findViewById(R.id.progressCompletion);
        progressSaving = findViewById(R.id.progressSaving);
        tvStamp = findViewById(R.id.tvStamp);
        btnSave = findViewById(R.id.btnSave);
        btnClear = findViewById(R.id.btnClear);
        btnViewList = findViewById(R.id.btnViewList);
    }

    /** Challenge 2: program dropdown. */
    private void setupProgramSpinner() {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.programs, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spProgram.setAdapter(adapter);
    }

    private void setupListeners() {
        TextWatcher watcher = new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
            @Override public void onTextChanged(CharSequence s, int st, int b, int c) {
                updateCompletion();
                updatePreview();
            }
            @Override public void afterTextChanged(Editable s) { }
        };
        etName.addTextChangedListener(watcher);
        etEmail.addTextChangedListener(watcher);

        rgLevel.setOnCheckedChangeListener((group, checkedId) -> updateCompletion());

        CompoundButton.OnCheckedChangeListener interestListener =
                (button, isChecked) -> updateCompletion();
        cbJava.setOnCheckedChangeListener(interestListener);
        cbKotlin.setOnCheckedChangeListener(interestListener);
        cbUi.setOnCheckedChangeListener(interestListener);

        swNotify.setOnCheckedChangeListener((button, isChecked) ->
                swNotify.setText(isChecked
                        ? R.string.notifications_on : R.string.notifications_off));

        sbExperience.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvExperienceValue.setText(getString(R.string.experience_value, progress));
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) { }
            @Override public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        imgAvatar.setOnClickListener(v -> spin(imgAvatar));

        btnSave.setOnClickListener(v -> saveProfile());
        btnClear.setOnClickListener(v -> clearForm());
        btnViewList.setOnClickListener(v -> openList());

        UiUtils.pressEffect(btnSave);
        UiUtils.pressEffect(btnClear);
        UiUtils.pressEffect(btnViewList);
    }

    /** Challenge 9: animate the move to the list screen. */
    @SuppressWarnings("deprecation")
    private void openList() {
        startActivity(new Intent(this, ProfileListActivity.class));
        overridePendingTransition(R.anim.fade_in, 0);
    }

    private void updatePreview() {
        String name = etName.getText().toString().trim();
        if (name.isEmpty()) {
            tvSubtitle.setText(R.string.subtitle_form);
        } else {
            tvSubtitle.setText(name);
        }
    }

    /** Each completed part of the form is worth 25%. */
    private void updateCompletion() {
        int score = 0;
        if (!etName.getText().toString().trim().isEmpty()) score += 25;
        if (Patterns.EMAIL_ADDRESS.matcher(etEmail.getText().toString().trim()).matches()) score += 25;
        if (rgLevel.getCheckedRadioButtonId() != -1) score += 25;
        if (cbJava.isChecked() || cbKotlin.isChecked() || cbUi.isChecked()) score += 25;

        progressCompletion.setProgress(score, true); // smooth, API 24+
        tvCompletion.setText(getString(R.string.completion_value, score));
    }

    private void saveProfile() {
        final String name = etName.getText().toString().trim();
        final String email = etEmail.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError(getString(R.string.error_name));
            etName.requestFocus();
            playAnim(etName, R.anim.shake);
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError(getString(R.string.error_email));
            etEmail.requestFocus();
            playAnim(etEmail, R.anim.shake);
            return;
        }
        if (rgLevel.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, R.string.error_level, Toast.LENGTH_SHORT).show();
            playAnim(rgLevel, R.anim.shake);
            return;
        }

        List<String> chosen = new ArrayList<>();
        if (cbJava.isChecked()) chosen.add(cbJava.getText().toString());
        if (cbKotlin.isChecked()) chosen.add(cbKotlin.getText().toString());
        if (cbUi.isChecked()) chosen.add(cbUi.getText().toString());
        if (chosen.isEmpty()) {
            Toast.makeText(this, R.string.error_interest, Toast.LENGTH_SHORT).show();
            playAnim(cbJava, R.anim.shake);
            playAnim(cbKotlin, R.anim.shake);
            playAnim(cbUi, R.anim.shake);
            return;
        }

        RadioButton selected = findViewById(rgLevel.getCheckedRadioButtonId());
        final Profile profile = new Profile(name, email,
                spProgram.getSelectedItem().toString(),
                selected.getText().toString(),
                TextUtils.join(", ", chosen),
                swNotify.isChecked(),
                sbExperience.getProgress());

        setSaving(true); // simulate a slow operation
        handler.postDelayed(() -> {
            ProfileStore.add(profile);
            setSaving(false);
            clearForm();
            spin(imgAvatar);
            showStamp();
            Toast.makeText(this, R.string.toast_saved, Toast.LENGTH_SHORT).show();
        }, 1200);
    }

    private void setSaving(boolean isSaving) {
        saving = isSaving;
        if (isSaving) {
            progressSaving.setAlpha(0f);
            progressSaving.setVisibility(View.VISIBLE);
            progressSaving.animate().alpha(1f).setDuration(200).start();
        } else {
            progressSaving.setVisibility(View.GONE);
        }
        btnSave.setEnabled(!isSaving);
        btnClear.setEnabled(!isSaving);
        btnViewList.setEnabled(!isSaving);
    }

    private void showStamp() {
        tvStamp.setVisibility(View.VISIBLE);
        tvStamp.setAlpha(1f);
        tvStamp.setScaleX(2f);
        tvStamp.setScaleY(2f);
        tvStamp.animate()
                .scaleX(1f).scaleY(1f)
                .setDuration(500)
                .setInterpolator(new BounceInterpolator())
                .withEndAction(() -> handler.postDelayed(
                        () -> tvStamp.setVisibility(View.GONE), 600))
                .start();
    }

    private void clearForm() {
        etName.setText("");
        etEmail.setText("");
        etName.setError(null);
        etEmail.setError(null);
        spProgram.setSelection(0);
        rgLevel.clearCheck();
        cbJava.setChecked(false);
        cbKotlin.setChecked(false);
        cbUi.setChecked(false);
        swNotify.setChecked(false);
        sbExperience.setProgress(0);
        updateCompletion();
    }

    private void playAnim(View view, int animResId) {
        view.startAnimation(AnimationUtils.loadAnimation(this, animResId));
    }

    private void spin(View view) {
        view.animate()
                .rotationBy(360f)
                .setDuration(600)
                .setInterpolator(new OvershootInterpolator())
                .start();
    }

    /** Challenge 4: keep the form through rotation. */
    @Override
    protected void onSaveInstanceState(@NonNull Bundle out) {
        super.onSaveInstanceState(out);
        out.putString(STATE_NAME, etName.getText().toString());
        out.putString(STATE_EMAIL, etEmail.getText().toString());
        out.putInt(STATE_PROGRAM, spProgram.getSelectedItemPosition());
        out.putInt(STATE_LEVEL, rgLevel.getCheckedRadioButtonId());
        out.putBoolean(STATE_JAVA, cbJava.isChecked());
        out.putBoolean(STATE_KOTLIN, cbKotlin.isChecked());
        out.putBoolean(STATE_UI, cbUi.isChecked());
        out.putBoolean(STATE_NOTIFY, swNotify.isChecked());
        out.putInt(STATE_EXPERIENCE, sbExperience.getProgress());
        out.putBoolean(STATE_SAVING, saving);
    }

    @Override
    protected void onRestoreInstanceState(@NonNull Bundle in) {
        super.onRestoreInstanceState(in);
        etName.setText(in.getString(STATE_NAME, ""));
        etEmail.setText(in.getString(STATE_EMAIL, ""));
        spProgram.setSelection(in.getInt(STATE_PROGRAM, 0));
        int level = in.getInt(STATE_LEVEL, -1);
        if (level != -1) rgLevel.check(level);
        cbJava.setChecked(in.getBoolean(STATE_JAVA));
        cbKotlin.setChecked(in.getBoolean(STATE_KOTLIN));
        cbUi.setChecked(in.getBoolean(STATE_UI));
        swNotify.setChecked(in.getBoolean(STATE_NOTIFY));
        sbExperience.setProgress(in.getInt(STATE_EXPERIENCE));
        updateCompletion();
        // A rotation during the save cancels the timer, so start it again
        if (in.getBoolean(STATE_SAVING)) saveProfile();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        handler.removeCallbacksAndMessages(null);
    }
}
```

### E. `AndroidManifest.xml`
Add this inside `<application>`, next to MainActivity. Keep `android:theme="@style/Theme.ProfileLab"` on the application tag.

```xml
<activity
    android:name=".ProfileListActivity"
    android:exported="false" />
```

On the existing `.MainActivity` tag, also add `android:windowSoftInputMode="adjustResize"`.

---

## 6. Challenge map

| # | Challenge | Where |
|---|---|---|
| 1 | String resources | `strings.xml` |
| 2 | Program Spinner, shown in list | `part_identity.xml`, `Profile`, `ProfileAdapter` |
| 3 | Row click Toast | `ProfileAdapter`, `showProfile()` |
| 4 | Rotation | `onSaveInstanceState`, `onRestoreInstanceState` |
| 5 | Persistence | `ProfileStore` (SharedPreferences) |
| 6 | Landscape layout | `layout-land/activity_main.xml` |
| 7 | Animation tweaks | `res/anim`, `spin()`, `showStamp()` |
| 8 | Button press effect | `UiUtils.pressEffect` |
| 9 | Screen transition | `openList()` |

## 7. Tests

| # | Action | Expected | Result |
|---|---|---|---|
| 1 | Open the app | Header with avatar and title; progress 0% | |
| 2 | Type a name | 25%; subtitle shows the name | |
| 3 | Type `abc`, then `abc@mail.com` | Only the valid email adds 25% | |
| 4 | Pick a year level | Only one selected; progress rises | |
| 5 | Tick and untick interests | Each works independently | |
| 6 | Toggle the switch | Label changes ON / OFF | |
| 7 | Drag the SeekBar | Value goes 0 to 10 | |
| 8 | Save with empty name | Error on name field | |
| 9 | Save a complete form | Spinner, toast, form clears | |
| 10 | Save 2 or 3, tap Saved | Listed newest first | |
| 11 | Delete rows | Row removed; empty message at zero | |
| 12 | Rotate with a half-filled form | Values stay; two columns in landscape | |
| 13 | Open the app | Avatar and form fade in | |
| 14 | Tap the avatar | One full spin | |
| 15 | Save with missing name or year | Field shakes | |
| 16 | Type a name | Progress bar glides | |
| 17 | Save a complete form | Spinner fades in; avatar spins; FILED stamp | |
| 18 | Open the list | Rows slide up one after another | |
| 19 | Tap a row | Toast with the profile | |
| 20 | Force-stop and reopen | Profiles still listed | |
| 21 | Pick a program and save | Program shows in the row | |
| 22 | Press any button | Shrinks, then returns | |
| 23 | Tap Saved | List screen fades in | |
| 24 | Rotate while saving | Save still completes, once | |

## 8. Concept notes (for explaining your work)

- **TextView** shows read-only text; style it with `textColor`, `textSize`, `textStyle`, `gravity`.
- **Button** reacts through `setOnClickListener`.
- **ImageView** resizes with `scaleType`; always give a `contentDescription`.
- **EditText** uses `inputType` for the keyboard; read with `getText().toString()`.
- **CheckBox** choices are independent; read with `isChecked()`.
- **RadioButton** goes in a RadioGroup so only one is chosen; read with `getCheckedRadioButtonId()`.
- **Switch** is two-state; `SwitchCompat` looks consistent across API levels.
- **ProgressBar** spins by default; the horizontal style uses `max` and `setProgress()`.
- **SeekBar** is dragged between 0 and `max`; listen with `OnSeekBarChangeListener`.
- **LinearLayout** arranges a row or column; `layout_weight` shares space.
- **ConstraintLayout** positions views relative to each other and the parent.
- **RecyclerView** reuses row views and needs a LayoutManager, Adapter and ViewHolder.
- **XML view animation** lives in `res/anim`: alpha, translate, scale, rotate, grouped with `<set>`.
- **ViewPropertyAnimator** (`view.animate()`) changes properties from code.
- **Interpolator** sets the speed curve.
- **Layout animation** plays on each child with a delay between them.
- `notifyItemRemoved` gives the delete fade and slide for free.

## 9. Submission checklist

- [ ] Builds and runs with no errors
- [ ] All nine view types appear and work
- [ ] LinearLayout, ConstraintLayout and RecyclerView are used
- [ ] Validation works on name, email, year level and interests
- [ ] Profiles can be saved, listed and deleted
- [ ] Fade, spin, shake, smooth progress and slide-in all work
- [ ] Challenges 1 to 9 checked on a device or emulator
- [ ] Your own screenshots of both screens attached
