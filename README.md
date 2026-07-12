# ⚡ Universal Unit Converter

A modern, fast, and beautifully designed Android application for real-time unit conversion. Built with a premium dark theme, micro-animations, and supporting conversions across multiple categories: Length, Weight, Temperature, and Volume.

---

## 📱 App Screens

Here is a preview of the high-fidelity user interface showing the conversion workflows:

```carousel
![Length Conversion Screen](docs/images/screen_length.png)
<!-- slide -->
![Temperature Conversion Screen](docs/images/screen_temperature.png)
```

---

## 🔄 Application Workflow

The diagram below shows the flow of data and control when a user interacts with the Unit Converter app:

```mermaid
graph TD
    Start([Launch App]) --> DefaultState[Default Category: Length<br>Default Units: Meter to Kilometer]
    DefaultState --> SelectCategory{Select Category}
    
    SelectCategory -->|Length| SetLength[Load Length Units & Factors]
    SelectCategory -->|Weight| SetWeight[Load Weight Units & Factors]
    SelectCategory -->|Temperature| SetTemp[Load Temp Units & Formulas]
    SelectCategory -->|Volume| SetVolume[Load Volume Units & Factors]
    
    SetLength --> UserInput
    SetWeight --> UserInput
    SetTemp --> UserInput
    SetVolume --> UserInput
    
    UserInput[Enter Numeric Value] --> ActionSelection{User Action}
    
    ActionSelection -->|Convert Clicked| PerformConv[Run Conversion Logic]
    ActionSelection -->|Swap Clicked| SwapUnits[Swap Spinner Selections]
    
    SwapUnits --> PerformConv
    
    PerformConv --> Validate[Validate Input is Numeric]
    Validate -->|Valid| Calculate[Calculate Result & Build Formula]
    Validate -->|Invalid| ShowError[Show Validation Error/Toast]
    
    Calculate --> Display[Animate & Display Result Card]
    Display --> End([Done])
```

---

## ✨ Features

- **Multi-Category Support**:
  - **📏 Length**: Meter, Kilometer, Centimeter, Millimeter, Mile, Yard, Foot, Inch.
  - **⚖️ Weight**: Kilogram, Gram, Milligram, Pound, Ounce, Metric Ton.
  - **🌡️ Temperature**: Celsius, Fahrenheit, Kelvin.
  - **🧪 Volume**: Liter, Milliliter, Cubic Meter, Gallon (US), Quart (US), Pint (US), Cup (US), Fluid Ounce (US).
- **Swap Units Capability**: Instantly swap 'From' and 'To' units with a smooth 180° rotating swap button.
- **Premium Dark UI**: Built with a curated dark color palette (#0D0F1A), high-contrast choice chips, and sleek cards.
- **Real-Time Formula Reference**: Explains the exact formula used for the conversion (e.g., `°F = (°C × 9/5) + 32` or conversion ratios).
- **Responsive Animations**: Elements slide in dynamically when results are computed.

---

## 🛠️ Tech Stack & Design System

- **Development Platform**: Android Studio (Java)
- **Minimum SDK**: API 21+
- **Layouts**: XML-based Responsive ScrollView & Constraint layouts.
- **Design Paradigm**: Material Design Components (Choice Chips, CardViews, TextInputEditText).
- **Design System Palette**:
  - **Background**: `#0D0F1A` (Deep Indigo-Black)
  - **Card Background**: `#161B2E` (Indigo-Slate)
  - **Accent Purple**: `#9B6DFF` (Interactive Elements)
  - **Accent Mint**: `#00D4AA` (Results/Outputs)

---

## ⚙️ Core Conversion Engine

The core math relies on a two-step conversion approach using a base reference unit:

1. **Linear Units (Length, Weight, Volume)**:
   All units are mapped against a base unit (e.g., Meter for length, Kilogram for weight) using constant multiplier factors.
   $$\text{Value in Base} = \text{Input Value} \times \text{Factor}_{\text{from}}$$
   $$\text{Final Result} = \frac{\text{Value in Base}}{\text{Factor}_{\text{to}}}$$

2. **Non-Linear Units (Temperature)**:
   Conversions use specific linear transformation formulas shifting offsets and ratios relative to Celsius:
   - **Celsius $\leftrightarrow$ Fahrenheit**: $F = C \times \frac{9}{5} + 32$
   - **Celsius $\leftrightarrow$ Kelvin**: $K = C + 273.15$

---

## 🚀 How to Run the Project

1. **Clone the Repository**:
   ```bash
   git clone <repository-url>
   ```
2. **Open in Android Studio**:
   - Launch Android Studio.
   - Go to `File` $\rightarrow$ `Open...` and select the directory containing the project.
3. **Build & Run**:
   - Connect an Android device with Developer Mode enabled, or start an Emulator.
   - Click the **Run** button (green play icon) in the Android Studio toolbar.
