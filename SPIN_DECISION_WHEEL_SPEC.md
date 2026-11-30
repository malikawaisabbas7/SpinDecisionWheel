# Spin Decision Wheel

The first release is a native Android app built in Kotlin with Jetpack Compose and Material 3, using MVVM architecture and Koin dependency injection in the existing project. Users can open a preset and spin immediately, or create a wheel for their own choices and reuse it later.

## What the app includes

| Feature | How it works |
| --- | --- |
| Food preset | Starts with Pizza, Burgers, Sushi, Pasta, Tacos, and Salad. |
| Movie Genres preset | Starts with Action, Comedy, Drama, Horror, Sci-Fi, and Animation. |
| Date Ideas preset | Coffee stroll, Bookshop browse, Picnic, Mini golf, Cook together, and Live music. |
| Weekend Plans preset | Local market, Nature trail, Museum, Bike ride, Board games, and Quiet morning. |
| Group Picks preset | Tell a joke, Pick a song, Start a game, Choose a snack, Ask a question, and Share a fun fact. |
| Yes / No preset | Gives Yes and No equal odds. |
| Custom wheels | Name a wheel and fill numbered rows, up to 12 options. Save it on the device, then reopen, edit, or delete it from the home screen. |
| Animated spin | A fixed pointer marks the result as the wheel slows to a stop. Each active entry has an equal chance of being selected. |
| Spin Again | Starts another spin with the current options. The same entry can win again. |
| Remove Winner | Removes the selected entry from the current wheel and updates the slices. The user chooses when to spin again. |

## How a decision works

1. Open the app and choose **Food**, **Movie Genres**, **Yes / No**, or a saved wheel. To start from scratch, tap **Create My Own Wheel**, enter a name and at least two nonblank choices, and save.
2. Tap the center of the wheel or **Spin**. The app randomly selects one active entry and animates the wheel so its slice stops under the pointer. Spin and editing controls are disabled during the animation.
3. Read the winning choice in the result sheet. Tap **Spin Again** or **Remove Winner**, or dismiss the sheet with **Decision made**, a tap outside, or a downward swipe. The open wheel displays **Last pick** after dismissal and clears it when a new wheel session starts.
4. If only one choice remains after a removal, the app shows it as the final choice and disables spinning until the wheel has at least two entries again.

## What gets saved

- Custom wheel names and entries are stored on the device and are available after reopening the app. No account or internet connection is needed for the wheel features.
- **Remove Winner** updates the saved list for a custom wheel. Edit the wheel to add the entry back.
- Removals from presets apply while that wheel is open. Reopening the preset restores its original entries.

## Reference audit

The reference is Denver Group’s **SpinDecide: Decision Wheel** (`com.denvergroup.spin_decide`). The developer’s description confirms food choices, a movie-genre picker, named custom wheels with user-entered choices, animated random selection, haptic feedback, and local storage of custom wheels and preferences without sign-up. Date night, parties, Truth or Dare, and deciding who goes first are advertised uses. Their placement and availability as dedicated presets are unverified. A Yes / No preset and the two post-spin actions are requirements for our app. Their availability in the reference is unverified. [Google Play](https://play.google.com/store/apps/details?id=com.denvergroup.spin_decide) · [Mirrored developer description](https://apkpure.net/spindecide-decision-wheel/com.denvergroup.spin_decide)

### Screen recording findings

Source is the supplied `20261127-1007-13.6663646.mp4`, approximately 96 seconds at 314 × 708 pixels, with Android animation scale set to 1× according to the user. Timestamps below are approximate.

| Time | Screen | Visible layout, wording, and interaction |
| --- | --- | --- |
| 0:00–0:13 | Food wheel | Back arrow and **What should we eat?** at the top. A food icon, **No debating. Just spin it.**, and a **6 choices on the wheel** pill sit above the wheel. The slices read Pizza, Sushi, Burger, Asian, Pasta, and Street food. The hub reads **SPIN** and the lower button reads **SPIN THE WHEEL**. The two observed results are **Asian** and **Sushi**. |
| 0:14–0:18 | Home | Small **SPINDECIDE** branding and larger **Decision Wheel** title, with a language pill at the upper right. The **Stop debating.** gradient banner uses a target illustration and a white **Create my own wheel** button with a plus. **Quick picks** shows a two-column grid, ordered Food and Movie night, Date night and Weekend plan, then Friends challenge and Who does it? The food card reads **What should we eat?**. Preset cards use an illustration, title, choice count, and trailing arrow beside the count. The **My wheels** section below has a circular plus and an empty-state card titled **Create your first wheel**. |
| 0:19–0:50 | New wheel | Back arrow, **New wheel** title, and top-right **Save**. The gradient intro reads **Build your own category** and uses a sparkle illustration. **Category name** appears above a text field with **e.g. Where should we go tonight?**. **Wheel values** has a count such as **4/12**. Four numbered option rows appear initially, with placeholders **Option 1** through **Option 4** and trailing circled-minus controls. **Add option** adds a row. **Save & open wheel** saves the named wheel and opens it directly. The recording creates **Working** with five choices. |
| 0:50–0:56 | Saved wheel spin | **Working** uses the same wheel layout, a sparkle icon, and a five-choice count. It lands on **less**. After the result is dismissed, **Last pick** displays **less**. |
| 0:59–1:05 | Language menu | The reference offers English and Hebrew. Switching to Hebrew translates visible home copy and mirrors the layout right to left. |
| 1:07–1:19 | Saved wheel management | The **Working** row appears under **My wheels** with a sparkle tile, choice count, and overflow menu with **Edit** and **Delete**. **Edit wheel** opens the populated editor. Removing a row updates the count from five to four, and saving returns to the wheel. **Delete this wheel?** explains that the category and its values will be removed from the device. The dialog offers **Cancel** and **Delete**. Confirming returns the saved section to its empty state. |
| 1:21–1:35 | Validation | An incomplete new-wheel save shows **Add a category name and at least 2 options.** near the bottom of the screen. |

### Reference spinner and result sheet

- A stationary gold pointer sits above the centerline. Bright slices and their radial labels rotate beneath it. The wheel has a purple rim and glow, a dark circular hub, and white sparkles over **SPIN**. It remains visible behind the result sheet.
- The lower button dims during the spin and displays **Spinning…** with a small progress glyph. The wheel visibly slows near the end. The first food spin is underway by 0:00.5 and the result sheet is visible at 0:05.2, so the observed spin-to-result sequence is roughly five seconds. The exact duration, spin count, easing curve, and random-selection method cannot be established from the sampled frames.
- The result is a dark bottom sheet with a dimmed backdrop, rounded top corners, a short drag handle, and a party-popper illustration. It shows **The wheel decided!**, the winning choice in larger bold text, and a pale lavender **Deal. Decision made.** button with a check icon. Dismissing the sheet restores the main spin button and reveals a **Last pick** card above it. The second food spin starts from the wheel screen.
- This recording shows no dedicated **Spin Again** or **Remove Winner** in the result sheet and no **Yes / No** in the visible presets. All three are required for our app. The ~5-second observed sequence, result sheet, and Last pick card describe the reference. The proposed app's spin timing and result layout are specified below.

### Reference visual review and open evidence

- Near-black backgrounds, dark plum cards, white headings, muted gray secondary text, pale lavender primary controls with dark text, and purple-to-magenta banners define the visible palette. Preset cards use rounded shapes and tinted circular illustration tiles. The editor has dark rounded input fields, circular row numbers, and outlined remove controls. The spin screen centers the wheel, leaves space above the lower action, and uses a dark gradient for the Last pick card. The letterforms appear sans-serif, with heavier headings and result text.

#### Screenshot measurements and screen inventory

Reviewed screenshots #1–#19 in attachment order. Locations and sizes below are approximate image pixels on the supplied 702 × 1600 captures, measured from the top left where coordinates are given. Android status and gesture bars are outside the app content. Pixel measurements describe this captured layout and vary with window size, density, font scale, and scroll position.

| Screen and evidence | Layout, icons, and states |
| --- | --- |
| Home header and banner (#1) | Main content starts about 35 px from both sides. The tracked, uppercase **SPINDECIDE** wordmark is pale lavender and sits above bold **Decision Wheel**. A roughly 135 × 78 px dark rounded **EN** control with an outlined white globe sits at the top right. The banner starts around y=240, measures 632 × 410 px, has about 60 px corner radii and about 43 px internal side padding. A target-and-dart illustration sits in a translucent outlined circle about 140 px across. Text reads **Stop debating.** and **Pick a category, spin the wheel, and let chance make the call.** The near-white create button is about 546 × 101 px with ~33 px corners, a purple plus, and bold dark-purple **Create my own wheel**. It opens the editor in the recording. |
| Preset grid and empty state (#1, #2) | **Quick picks** is followed by **Ready-made wheels for everyday debates**. Cards are about 304 × 311 px with ~48 px radii, 24 px horizontal and vertical gaps, and a subtle outline and upper plum glow. Each stacks a circular icon tile, centered bold title, muted count, and right arrow. Icon tiles appear about 112–146 px across, with glyphs about 60–95 px across. Longer titles wrap. **My wheels** and **Your own saved categories and values** sit below the grid, with a ~78 px circular plus on the right. The outlined dark empty-state card is about 632 × 201 px, enclosing a ~94 px rounded-square plus tile and **Create your first wheel** above **You choose the category name and every value.** |
| Editor and validation (#3, #4, #19) | Around 39 px page gutters. Top row has a light ~32 px back arrow, regular-weight **New wheel**, and lavender **Save**. The ~624 × 338 px gradient banner has ~56 px corners and ~39 px padding, with a gold sparkle, **Build your own category**, and **Name it, add any values you want on the wheel, and keep it saved on this device.** Name input is ~624 × 110 px. Option inputs are ~434 × 110 px with ~33 px corners and ~30 px side text padding. Rows are ~20 px apart, with ~66 px number circles and ~39 px outlined circled-minus glyphs. At **2/12**, both minus icons appear disabled. **Add option** is a ~624 × 101 px outlined button with a lavender plus. **Save & open wheel** is a ~624 × 109 px filled button with a dark checkmark and bold label. The incomplete-save message sits in a light strip just above the system gesture bar. |
| Wheel ready and spinning (#5, #6, #10–#16) | Back arrow at left, centered regular title, category illustration, **No debating. Just spin it.**, then a dark count pill about 341 × 74 px. The center is around (351, 789), the bright outer rim is ~520 px across, and the hub including its border is ~179 px across. A top pointer roughly 90 px wide tapers toward a glowing dot. The hub is dark with a white sparkle mark and **SPIN**. Slices have gradients/highlights, thin dividers, small light dots, and bold white radial labels in translucent rounded chips. Some long labels wrap mid-word or truncate. The bottom spin button is ~640 × 121 px with ~42 px corners and a dice icon. During a spin the fill dims and a circular-arrows icon replaces the dice beside **Spinning...**. |
| Result sheet and dismissed state (#7, #17, #18) | The result is an inset dark plum panel around x=27, y=1010, width 648 px, height 531 px. All four corners are rounded (~60 px). It dims the surrounding content. A centered ~86 × 10 px handle sits above a ~90 px party-popper illustration, **The wheel decided!**, and the bold full winner, e.g. **tomorrow**. The checkmark button is ~558 × 105 px with lavender fill. After dismissal, a ~640 × 146 px **Last pick** gradient card sits about 23 px above the spin button. It includes a white star emblem in a ~86 px dark circular tile, muted label, and bold winner. **Together** and **Pizza** are shown centered under the pointer in these states. |
| Saved row, menu, and delete (#8, #9) | The Workout row is about 632 × 141 px with a ~94 px gradient sparkle tile, bold **Workout**, muted **4 values**, and a vertical three-dot control. The anchored charcoal menu is ~219 × 218 px and shows **Edit** above **Delete**. The centered confirmation is ~546 × 405 px with ~56 px corners and ~47 px inner side padding, over a dark scrim. Copy reads **Delete this wheel?** and **The category and its values will be removed from this device.** **Cancel** is lavender text. **Delete** is a lavender pill with dark text. |

Approximate visible palette, expressed as visual hex estimates for the reference captures: background `#100E14`, card base `#1A1624`, fields `#1B1A1F`, menu `#222025`, dialog `#2B282F`, primary text `#F3EEF5`, muted text `#938E99`, lavender fill `#D0B8FC`, dark action ink `#30204D`. The hero shifts from deep indigo through violet to magenta/pink. **Last pick** shifts from dark violet to navy/teal. Six-slice wheels start clockwise with purple, pink, orange, yellow, teal, and cyan. These estimates describe JPEG appearance and lighting effects.

Type appears upright sans-serif. Approximate visible letter heights are 36–46 px for large headings and winner text, 30–34 px for regular screen headers and dialog titles, 22–28 px for card titles and action labels, 18–23 px for supporting text and fields, and 17–21 px for wheel labels. Section headings, card titles, the winner, and the main spin label use heavier weight. Top-bar titles and body copy are lighter. The wordmark has visible extra tracking; body text wraps with more vertical spacing than slice labels. The type family, numeric weights, configured sizes, line heights, and tracking are unverified.

#### Reference presets

Choices below follow clockwise order starting immediately to the right of the pointer in the idle screenshots. The user confirmed that the reference app displays the four ellipsized labels that way by default. They are recorded as displayed, with no expanded wording assumed.

| Screen | Icon | Visible choices |
| --- | --- | --- |
| What should we eat? (#10) | White plate, fork, and knife | Pizza · Sushi · Burger · Asian · Pasta · Street food |
| Movie night (#11, duplicate #12) | Green and white clapperboard | Comedy · Action · Thriller · Romance · Animation · Random classic |
| Date night (#13) | Purple heart | Cocktails · Restaurant · Sunset walk · Home date · Dessert run · Surprise me |
| Weekend plan (#14) | Yellow sun | Beach · Hike · Brunch · Road trip · Stay home · Try something… |
| Friends challenge (#15) | Outlined box with an X, apparently a fallback glyph | Truth · Dare · Tell a story · Choose the m… · Buy snacks · Pick the next pl… |
| Who does it? (#16) | Gold broom | You · Me · Together · Rock-paper… |

#### Remaining reference questions

The follow-up clip `20261127-1059-53.6289903.mp4` shows a cropped view of the Codex conversation. The user subsequently confirmed these reference behaviors directly:

- Both the center **SPIN** hub and the lower **SPIN THE WHEEL** button start a spin.
- Tapping outside the result sheet or swiping it down dismisses it. The confirmation button is also shown in the original recording.
- Pressing **Back** with unsaved editor changes returns to the previous screen without a prompt. At **12/12**, **Add option** is disabled.
- After spinning Food and dismissing the result, **Last pick** is visible on the open wheel. The user confirmed that the card is absent when returning Home and reopening Food without another spin. It is also absent after closing the app from Android’s recent apps, relaunching, and reopening Food. The Food result therefore behaves as temporary screen state in both tested flows.

The current editor also returns immediately when the user presses Back with unsaved changes.

- The main screens and all six preset layouts are covered. The default ellipsized labels are documented. A source asset or a screenshot from a device that renders the Friends challenge glyph could confirm the intended icon.
- The user reported no audible sound or felt vibration during the tested spins. The store description advertises haptic feedback, so the firsthand observation is recorded for the tested setup.
- Exact source colors, font settings, Android `dp`/`sp` values, and animation parameters require source or runtime evidence. The screenshots and recording are enough to review the main visible flows and inform the distinct English-only design below.

## Proposed Android design

The first release is English-only. The launch UI has no language switcher. Keep app-owned copy in Android string and plural resources so translations can be added later. User-entered names and choices are preserved as entered, subject to the editor’s whitespace rules.

The values and copy below are design decisions for Spin Decision Wheel. Use `dp` for layout and `sp` for type. All screen measurements start inside the Android system bar and display cutout insets. At 360 dp wide, the main content is 320 dp wide. Give scrollable pages 20 dp side margins, 16 dp top spacing, and 24 dp bottom spacing. Constrain content to 560 dp on wider screens and center it. Let text wrap and cards grow at large font scales. Keep interactive targets at least 48 × 48 dp.

### Color and type

| Use | Color |
| --- | --- |
| Screen background | `#121321` |
| Sheet, saved cards, and app surfaces | `#242339` |
| Headings, winner, card titles | `#F7F8FF` |
| Secondary text, counts, placeholder text | `#C3BBD4` |
| Borders | `#5B526F` |
| Primary action, focus, neutral action icons | `#B8B3FF` |
| Primary button text and icons | `#211B50` |
| Errors and delete action | `#FF9DAD` |
| Disabled button fill and text | `#322C49` and `#C3BBD4` |

Use Android’s default sans-serif (Roboto on stock Android). Use upright text throughout. Text padding comes from its container. The table specifies the text styles across the screens.

| Role | Size / line height | Weight | Letter spacing |
| --- | --- | --- | --- |
| Home title | 28 / 34 sp | Bold 700 | 0 sp |
| Wheel and editor titles, dialog title | 22 / 28 sp | Semibold 600 | 0 sp |
| Winning option | 28 / 34 sp | Bold 700 | 0 sp |
| Section heading, card title | 16 / 22 sp | Semibold 600 | 0 sp |
| Field input | 16 / 24 sp | Regular 400 | 0 sp |
| Button text and result label | 14 / 20 sp | Semibold 600 | 0.1 sp |
| Counts, help, errors, dialog body | 14 / 20 sp | Regular 400 | 0 sp |
| Wheel slice text | 12 / 16 sp | Semibold 600 | 0 sp |

### Home screen

Show a small **SPIN** wordmark over **Decision Wheel**, followed by an indigo-to-berry **Let the wheel decide** panel with original orbit artwork and the create action, then **Quick picks**. Use a two-column grid with Food and Movie Genres, Date Ideas and Weekend Plans, then Group Picks and Yes / No. Each row uses equal-height cards with centered illustrations, titles, and a plain choice-count line with a small arrow. Use 12 dp gaps and 14 dp horizontal padding. Cards have a subtle halo over a vertical gradient, 28 dp corners, 78 dp circular illustration medallions, 18 sp titles, and a 164 dp minimum height. Tapping a card opens its wheel.

| Card title and subtitle | Card gradient, top-left to bottom-right | Outlined icon | Icon tile and tint |
| --- | --- | --- | --- |
| Food · 6 options | `#34263F` → `#20192D` | Plate and fork | `#5C4063` / peach accent |
| Movie Genres · 6 options | `#362941` → `#201A30` | Filmstrip | `#574364` / mint accent |
| Date Ideas · 6 options | `#422940` → `#261D37` | Folded heart | `#684564` / rose accent |
| Weekend Plans · 6 options | `#3D2E46` → `#231B31` | Mountains and sun | `#5D4867` / amber accent |
| Group Picks · 6 options | `#372A45` → `#211A34` | Overlapping chat bubbles | `#59436F` / lavender accent |
| Yes / No · 2 options | `#362C49` → `#221D35` | Check and cross | `#4F416A` / mint and lavender |

Place **Create My Own Wheel** inside the introduction panel. The full-width pale lavender button has indigo text and a plus icon.

Place **My Wheels** 24 dp after the presets. Provide a plus button alongside the heading. With no saved wheels, show a tappable **Create your first wheel** card 8 dp below it. Otherwise show one dark surface card per wheel, with the same sizing and spacing as presets, a 1 dp border, and a 24 dp outlined wheel icon in a 44 dp blue tile with a lavender icon. Show the wheel name and **{count} options** or **1 option**. Tapping the card opens the wheel. A trailing 24 dp outlined overflow icon in a 48 dp touch target opens **Edit Wheel** and **Delete Wheel**. Deletion opens **Delete wheel?** with **“{wheel name}” will be removed from this device.**, **Cancel**, and **Delete**. Cancel closes the dialog. Delete removes the local record and refreshes the list.

### Create My Own Wheel and Edit Wheel

- Open a full create screen titled **New Wheel** with empty fields. For edits, show **Edit Wheel** and prefill the saved name and options. Both screens use the shared page insets. Place a 24 dp outlined back arrow in a 48 dp touch target beside the title. Put the form 24 dp below the header.
- Show the original three-star illustration above the **Build your own category** title, followed by a persistent **Category name** label and a field with an example placeholder, and **Wheel values** with a plain current/maximum count at the right. Use dark filled fields with 20 dp corners and 38 dp minimum circular row badges. New wheels start with four numbered rows. **Add option** is disabled at 12 rows. Remove controls use 20 dp glyphs in 48 dp touch targets and are disabled at two rows. Older saved wheels with more than 12 entries keep all their entries until the user removes rows and saves.
- Keep **Back** and **Save** fixed at the top while the form scrolls. Offer a lower **Save & Open Wheel** action for new wheels or **Save Wheel** for edits. Trim the title and row values, ignore blanks, and preserve row order, IDs, and duplicate labels. Require a name and at least two nonblank options. Invalid saves keep the draft, and show a single pale validation strip fixed at the bottom of the editor.
- Saving a new wheel keeps it on the device and opens its spin screen. Saving an edit updates the existing wheel. The back arrow and Android Back return to the previous screen without a prompt and discard unsaved edits.

### Wheel and result

- The header displays the wheel name with the same back control as the editor. Use an outlined 24 dp pencil icon with a 48 dp touch target and the accessible label **Edit Wheel** for custom wheels.
- Center the wheel title and place a live choice count in a pill above the wheel. In taller windows, show the standalone category illustration and a brief spin instruction above the count. Use a taller beveled amber pointer with a rounded cap and lit tip, a vivid violet-to-blue rim with a dark outer band and broader halo, and radial shades of violet, teal, rose, blue, magenta, and amber. Add thin dividers and small slice markers. Highlight the winning slice after it stops at the pointer. Bold white labels sit on lighter translucent chips tinted by their slice. Elide long labels as needed and provide complete labels in the **Options** list.
- Place the full-width, 60 dp-tall **SPIN THE WHEEL** button with a dice icon below the wheel. Keep a 20 dp gap in compact windows and increase it up to 92 dp on taller displays. Use an adaptive 52–76 dp center control labeled **SPIN**. Use a 304 dp maximum artwork area and scale the wheel down in short windows. While spinning, show a progress ring beside **Spinning…** and disable spin and edit actions. Pick one entry uniformly before starting the animation, then decelerate over 4.8 seconds to its slice center. Respect the system animation setting.
- Reveal and announce the result in a scrollable bottom sheet with an inset dark-plum panel with 32 dp corners and a decorative handle. **The wheel decided** appears above the selected value under an original lavender confetti illustration. Use 34 sp for the winner on the sheet. Place the outlined **Spin Again** and **Remove Winner** actions above the filled lavender, pill-shaped **Decision made** button. Put the secondary actions side by side when space and font scale allow. After dismissal, show an indigo-to-navy **Last pick** card with a starburst badge, the regular **SPIN THE WHEEL** button, and **Remove Winner** below the wheel for the rest of the open wheel session.
- **Spin Again** can land on the same entry. **Remove Winner** removes the exact selected slice, clears the current result, and shows **Spin** for the remaining entries. With one entry left, show **Final choice** and its name, disable spinning, and keep editing available for custom wheels. Preset changes reset on reopening. Custom-wheel changes persist.

## Asset production plan

The workspace currently has a Compose starter screen, theme files, adaptive launcher XML, and launcher WebP variants. The following inventory covers the planned first release. Asset creation begins once implementation is approved.

| Asset | How to create it |
| --- | --- |
| Launcher icon and launch graphic | Draw an original segmented wheel with a fixed pointer as a vector. Use `#4F46C8` for the adaptive background and `#FFFFFF`, `#CFEFE4`, and `#FFE0D1` for the mark. Use Android Studio Image Asset Studio to preview masks and generate adaptive, round, and legacy launcher resources for the existing Android version range. Reuse the mark and `#121321` background for the system launch screen. |
| Food, Movie Genres, Yes / No, saved wheel | Use outlined restaurant, movie, check-circle, and wheel marks. Import individual Material-style vectors with Android Studio Vector Asset Studio where available. Draw the wheel mark as an original vector with a ring, hub, and radial dividers. Use 24 dp glyphs inside the 44 × 44 dp tiles and apply the per-card tints defined above. |
| Navigation and action icons | Use outlined chevron (20 dp), plus (20 dp), back arrow (24 dp), overflow (24 dp), and pencil (24 dp). Use the specified text or action tint. Back, overflow, and pencil are standalone 48 dp touch targets. Decorative icons inherit the card or button label for accessibility. Back, overflow, and edit controls have their own spoken labels. |
| Preset, saved-wheel, and result cards | Build with Compose surfaces and shapes. Draw each preset’s diagonal two-stop gradient with a Compose brush. Use dark fills and the shared border on saved and result cards. Render the leading icon tile as its own rounded shape. Use the card dimensions and padding above. |
| Create, save, spin, and result buttons | Use reusable Compose button styles for **Create My Own Wheel**, **Save Wheel**, **Spin**, **Spin Again**, and **Remove Winner**. Share height, shape, type, and disabled styling. Use Material 3 dialog text buttons for **Cancel** and **Delete**. Use the primary tint for standard dialog actions and the error tint for destructive actions. |
| Fields, menus, and dialogs | Use Material 3 primitives with the specified dark surfaces, typography, borders, focus and error colors. Put app-owned labels, errors, and accessibility text in Android string resources. Use plurals for entry counts. Use normal Material press feedback on interactive surfaces. |
| Spinner graphics | Draw slices, labels, and pointer at runtime with Compose Canvas. Use the wheel palette and pointer size above. Generate one equal slice per active entry. Use the separate options list for complete label text. |
| Fonts and colors | Use the Android system sans-serif and the type scale above. Put semantic colors, six slice fills, each preset gradient, and tile tints in shared Compose theme tokens. Match the Android launch resources to the theme. Preview the colors and type on device and in Compose previews. |

The asset set is vector and code drawn. The spin has no frame sequence or video asset. No photos, downloadable fonts, music, sound effects, or confetti are planned for this release. Use the platform press ripple and screen-reader result announcement. Haptic feedback is described in the reference listing and is outside the current build scope.

### Spinner construction and motion

1. Allocate a square canvas with room above it for the fixed pointer. Draw arcs around the center, starting at the top. For `n` entries, each slice spans `360° / n`. Rotate the arc and label layer as a unit while keeping the pointer stationary. Lay out each label on the slice’s centerline and elide or omit it when the measured text would cross the slice boundary. Draw the one-entry state as a full circle.
2. Take a snapshot of the active entries and select one index uniformly. Compute its slice-center angle. For the next clockwise stop, take `(-sliceCenter - currentRotation) mod 360°` as a nonnegative delta and add four full turns. Angles in this calculation are relative to the top of the wheel. Animate from the current angle to that stop so successive spins begin at the wheel’s current orientation.
3. Use Compose `Animatable` with a 4.8-second tween that eases out. Keep the chosen entry ID and target angle in screen state. Accept one spin at a time. Reveal **Winner** when the spin finishes and announce the winning text once. When system animations are disabled, snap to the target and reveal the same result.
4. Preserve the selected entry across rotation and screen recreation. If an in-flight spin is interrupted by recreation, settle on its stored target and display that result. Removing a winner targets its stable entry ID, which keeps duplicate labels independent. Update the slices only after the removal succeeds for a saved wheel.

## Required architecture and tools

Use a single Android app module and one activity with Kotlin, Jetpack Compose, Material 3, and Gradle Kotlin DSL. The project already uses those tools and declares a minimum Android API level of 24. Implement MVVM with Koin for dependency injection. Keep presets, saved data, rendering, and screen state in separate packages in that module.

| Area | Responsibility |
| --- | --- |
| View · UI and navigation | Compose screens for Home, Wheel, and Create/Edit, with Navigation Compose routes and stable wheel IDs. Keep layout, press feedback, and drawing in UI components. Hoist shared card and button styling into the theme or reusable composables. |
| ViewModel · Screen state | Use Koin-provided AndroidX ViewModels with immutable `StateFlow` UI state and lifecycle-aware collection. Send actions such as save, spin, and remove to the ViewModel. Use `SavedStateHandle` for route arguments, current spin outcome and target, and recoverable edit state. Keep per-frame animation in Compose. |
| Model · Wheel rules | Use plain Kotlin for entry validation, uniform selection, removal by ID, and angle calculations. Give custom wheels and entries stable IDs. Keep presets as immutable Kotlin data and manage preset removals in screen state. |
| Model · Local persistence | Use one Preferences DataStore instance behind a wheel repository. Store a versioned JSON collection with Kotlin serialization. Use DataStore transactions for create, edit, delete, and remove operations. Expose the saved collection as a `Flow`. Remember unsaved input if a write fails and show **Couldn’t save changes. Try again.**. |
| Dependency injection | Start Koin once from the application entry point. Register the DataStore and repository as application-scoped singletons. Register Home, Wheel, and Editor ViewModels with Koin and resolve them at their Navigation Compose destinations so each follows its back stack entry lifecycle. Pass dependencies through constructors and use the destination’s saved state for route arguments. Keep reusable composables and Kotlin wheel rules independent of the Koin container. |
| Android backup | The starter manifest enables backup. Exclude the wheel store from cloud backup and device transfer rules to keep wheel data on the originating device. |
| Tooling | Use Android Studio Vector Asset Studio and Image Asset Studio for vector and launcher resources, Compose previews for layout, and an Android emulator or device to verify the flow and motion. Use Gradle for builds and the existing JUnit and Compose UI test tooling for wheel rules and end-to-end behavior. |

The single app module contains the Compose views, ViewModels, model and data code, and Koin registrations. A database becomes useful if the app later needs indexed queries or substantial history. The first release stores a small local collection and needs no server or account service.

## Implementation readiness

- **Approval and scope.** Status is document review only. Start app implementation, asset generation, dependency changes, and build commands after the user explicitly approves building.
- **Required stack.** Kotlin, Jetpack Compose with Material 3, MVVM, and Koin dependency injection.
- **Product requirements.** The first release includes six presets, named custom wheels saved on-device, animated equal-odds spins, Spin Again, and Remove Winner. The screen and asset specifications above define the proposed Android design.
- **Reference review status.** The supplied recording covers the core flows. The remaining evidence is listed under **Reference visual review and open evidence**. The app and its assets stay read-only until explicit approval to build.
- **Environment.** After approval, verify the Gradle wrapper, Java and Android SDK setup, and starter debug build. Confirm an emulator or device is visible to ADB. The earlier ADB check failed to start its daemon, so device verification is pending.

## End-to-end app flow

| Entry point | User action and next state |
| --- | --- |
| Launch → Home | Show the six presets, Create My Own Wheel, and the locally saved wheels or the empty state. Tapping any wheel opens its spin screen. |
| Home → Create Wheel | Enter a name and fill up to 12 numbered rows. Save validates the name and at least two nonblank choices. On success, persist the new wheel and open it. On failure, retain the form and show the relevant error. |
| Saved wheel → Edit Wheel | Open from the saved card menu or the wheel screen. Prefill the form. Save updates the same wheel and returns to the originating screen. Back discards pending edits and leaves the editor without a prompt. |
| Home → Delete Wheel | Open the saved card menu and confirm deletion. Cancel returns to Home. Successful deletion removes the card from the saved list. |
| Wheel → Spinning → Winner | Pick one active entry, animate its slice to the pointer, then show and announce the result. Ignore repeated taps during the animation. |
| Winner → Spin Again | Start a fresh spin with the current entries. The same entry may win again. |
| Winner → Remove Winner | Remove the winning entry by ID and clear the result. If two or more entries remain, the wheel is ready to spin. If one remains, show Final choice and disable spinning. Persist custom-wheel removals. Reopening a preset restores its original entries. |
| Return to Home or relaunch | Home reflects saved custom-wheel changes. A relaunched app can reopen any saved wheel. If Android recreates an open wheel screen during a spin, settle on the stored winner. |

## Architecture workflow

Koin assembles the repository and screen ViewModels through constructor injection. In MVVM, the Compose View sends user actions to the destination’s ViewModel and observes its state. The Model contains the Kotlin wheel rules and the repository-backed saved data. The ViewModel calls the plain Kotlin wheel rules for validation, selection, removal, and angle calculation. Saved-wheel changes go through the repository to a single DataStore instance. The repository exposes the persisted wheel collection as a flow. ViewModels publish screen state through `StateFlow`, and Compose renders it. Wheel rotation stays in the UI layer while the pending winner and stop angle are retained in screen state. Navigation passes wheel IDs so screens can resolve presets or saved records without passing entire wheel payloads.

## Build and testing process

1. **Establish a baseline.** After approval, run `./gradlew.bat :app:assembleDebug` from the workspace and confirm Android SDK and JDK compatibility. Check `adb devices -l` before scheduling device verification. Record any baseline failures before changing the app.
2. **Set up MVVM and Koin.** Add compatible Koin dependencies to the Gradle version catalog, configure application startup, and register the repository, DataStore, and destination ViewModels. Verify that Koin resolves all three ViewModels, that wheel and editor routes receive the expected IDs, and that navigation uses a single app-wide repository and DataStore.
3. **Implement and test wheel rules and storage.** Add presets, stable wheel and entry IDs, editor validation, random index selection, stop-angle calculation, and repository operations. Use unit tests with controlled selections to verify that each slice can land under the pointer, including when a spin starts from a nonzero angle. Verify duplicate labels are removed by ID and persisted data round-trips. Test ViewModels with fake repository dependencies supplied through their constructors.
4. **Build and connect the screens.** Add the theme tokens, vector icons, cards, buttons, and Canvas wheel. Connect Home, Create/Edit, Wheel, and deletion confirmation. Use Compose UI tests to verify preset routing, creation and editing, validation messages, cancellation, and saved-wheel deletion.
5. **Verify spinning and results.** Check pointer and result agreement, single-spin input, Spin Again, Remove Winner, and the final-choice state. Verify preset reset and saved-wheel persistence after reopening the app. Exercise rotation during a spin and the reduced-motion path.
6. **Verify the Android build on device or emulator.** Run `./gradlew.bat :app:testDebugUnitTest :app:lintDebug` and, with a connected target, `./gradlew.bat :app:connectedDebugAndroidTest`. Manually check small screens, large fonts, TalkBack, keyboard visibility in the editor, and the complete offline flow. Record test results and any unverified cases.
