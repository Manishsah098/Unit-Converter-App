package com.oasis.unitconverter;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.*;
import android.graphics.Color;
import android.text.TextUtils;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    // ─── UI References ────────────────────────────────────────────────────────
    private ChipGroup chipGroupCategory;
    private Chip chipLength, chipWeight, chipTemperature, chipVolume;
    private Spinner spinnerFrom, spinnerTo;
    private TextInputEditText editInput;
    private TextInputLayout inputLayout;
    private TextView tvResult, tvResultUnit, tvFormula;
    private ImageButton btnSwap;
    private Button btnConvert;

    // ─── State ────────────────────────────────────────────────────────────────
    private int currentCategory = 0; // 0=Length, 1=Weight, 2=Temperature, 3=Volume

    // ─── Unit Arrays ──────────────────────────────────────────────────────────
    private final String[] LENGTH_UNITS = {
        "Meter", "Kilometer", "Centimeter", "Millimeter",
        "Mile", "Yard", "Foot", "Inch"
    };
    private final String[] WEIGHT_UNITS = {
        "Kilogram", "Gram", "Milligram", "Pound", "Ounce", "Metric Ton"
    };
    private final String[] TEMP_UNITS = {
        "Celsius", "Fahrenheit", "Kelvin"
    };
    private final String[] VOLUME_UNITS = {
        "Liter", "Milliliter", "Cubic Meter", "Gallon (US)", "Quart (US)", "Pint (US)", "Cup (US)", "Fluid Ounce (US)"
    };

    // ─── Conversion factors relative to base unit ─────────────────────────────
    // Base: Meter
    private final double[] LENGTH_FACTORS = {
        1.0,            // Meter
        1000.0,         // Kilometer
        0.01,           // Centimeter
        0.001,          // Millimeter
        1609.344,       // Mile
        0.9144,         // Yard
        0.3048,         // Foot
        0.0254          // Inch
    };
    // Base: Kilogram
    private final double[] WEIGHT_FACTORS = {
        1.0,            // Kilogram
        0.001,          // Gram
        0.000001,       // Milligram
        0.45359237,     // Pound
        0.028349523,    // Ounce
        1000.0          // Metric Ton
    };
    // Base: Liter
    private final double[] VOLUME_FACTORS = {
        1.0,            // Liter
        0.001,          // Milliliter
        1000.0,         // Cubic Meter
        3.785411784,    // Gallon (US)
        0.946352946,    // Quart (US)
        0.473176473,    // Pint (US)
        0.2365882365,   // Cup (US)
        0.0295735296    // Fluid Ounce (US)
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bindViews();
        setupCategoryChips();
        setupSpinners(LENGTH_UNITS);
        setupConvertButton();
        setupSwapButton();
    }

    // ─── Bind Views ───────────────────────────────────────────────────────────
    private void bindViews() {
        chipGroupCategory  = findViewById(R.id.chipGroupCategory);
        chipLength         = findViewById(R.id.chipLength);
        chipWeight         = findViewById(R.id.chipWeight);
        chipTemperature    = findViewById(R.id.chipTemperature);
        chipVolume         = findViewById(R.id.chipVolume);
        spinnerFrom        = findViewById(R.id.spinnerFrom);
        spinnerTo          = findViewById(R.id.spinnerTo);
        editInput          = findViewById(R.id.editInput);
        inputLayout        = findViewById(R.id.inputLayout);
        tvResult           = findViewById(R.id.tvResult);
        tvResultUnit       = findViewById(R.id.tvResultUnit);
        tvFormula          = findViewById(R.id.tvFormula);
        btnSwap            = findViewById(R.id.btnSwap);
        btnConvert         = findViewById(R.id.btnConvert);
    }

    // ─── Category Chips ───────────────────────────────────────────────────────
    private void setupCategoryChips() {
        chipGroupCategory.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            editInput.setText("");
            resetResult();
            if (id == R.id.chipLength) {
                currentCategory = 0;
                setupSpinners(LENGTH_UNITS);
            } else if (id == R.id.chipWeight) {
                currentCategory = 1;
                setupSpinners(WEIGHT_UNITS);
            } else if (id == R.id.chipTemperature) {
                currentCategory = 2;
                setupSpinners(TEMP_UNITS);
            } else if (id == R.id.chipVolume) {
                currentCategory = 3;
                setupSpinners(VOLUME_UNITS);
            }
        });
        chipLength.setChecked(true);
    }

    // ─── Spinners ─────────────────────────────────────────────────────────────
    private void setupSpinners(String[] units) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
            this,
            R.layout.spinner_item,
            units
        );
        adapter.setDropDownViewResource(R.layout.spinner_dropdown_item);
        spinnerFrom.setAdapter(adapter);
        spinnerTo.setAdapter(adapter);
        // Default: From = index 0, To = index 1
        spinnerFrom.setSelection(0);
        if (units.length > 1) spinnerTo.setSelection(1);
    }

    // ─── Convert Button ───────────────────────────────────────────────────────
    private void setupConvertButton() {
        btnConvert.setOnClickListener(v -> {
            // Animate button
            v.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.fade_in));
            performConversion();
        });
    }

    // ─── Swap Button ──────────────────────────────────────────────────────────
    private void setupSwapButton() {
        btnSwap.setOnClickListener(v -> {
            int fromPos = spinnerFrom.getSelectedItemPosition();
            int toPos   = spinnerTo.getSelectedItemPosition();
            spinnerFrom.setSelection(toPos);
            spinnerTo.setSelection(fromPos);
            // Rotate animation
            v.animate().rotation(v.getRotation() + 180f).setDuration(300).start();
            // Re-run conversion if there was a value
            if (!TextUtils.isEmpty(editInput.getText())) {
                performConversion();
            }
        });
    }

    // ─── Core Conversion Logic ────────────────────────────────────────────────
    private void performConversion() {
        String inputStr = editInput.getText() != null ? editInput.getText().toString().trim() : "";

        // Validation
        if (TextUtils.isEmpty(inputStr)) {
            Toast.makeText(this, "⚠️ Please enter a value to convert", Toast.LENGTH_SHORT).show();
            inputLayout.setError("Value is required");
            return;
        }
        inputLayout.setError(null);

        double inputValue;
        try {
            inputValue = Double.parseDouble(inputStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "⚠️ Invalid number — please enter a valid numeric value", Toast.LENGTH_SHORT).show();
            inputLayout.setError("Enter a valid number");
            return;
        }

        int fromIdx = spinnerFrom.getSelectedItemPosition();
        int toIdx   = spinnerTo.getSelectedItemPosition();
        String fromUnit = spinnerFrom.getSelectedItem().toString();
        String toUnit   = spinnerTo.getSelectedItem().toString();

        double result;
        String formula;

        switch (currentCategory) {
            case 0: // Length
                result  = convertLinear(inputValue, fromIdx, toIdx, LENGTH_FACTORS);
                formula = buildLinearFormula(fromUnit, toUnit, LENGTH_FACTORS[fromIdx], LENGTH_FACTORS[toIdx]);
                break;
            case 1: // Weight
                result  = convertLinear(inputValue, fromIdx, toIdx, WEIGHT_FACTORS);
                formula = buildLinearFormula(fromUnit, toUnit, WEIGHT_FACTORS[fromIdx], WEIGHT_FACTORS[toIdx]);
                break;
            case 2: // Temperature
                result  = convertTemperature(inputValue, fromIdx, toIdx);
                formula = buildTempFormula(fromIdx, toIdx);
                break;
            case 3: // Volume
                result  = convertLinear(inputValue, fromIdx, toIdx, VOLUME_FACTORS);
                formula = buildLinearFormula(fromUnit, toUnit, VOLUME_FACTORS[fromIdx], VOLUME_FACTORS[toIdx]);
                break;
            default:
                return;
        }

        displayResult(inputValue, fromUnit, result, toUnit, formula);
    }

    // ─── Linear Unit Conversion ───────────────────────────────────────────────
    private double convertLinear(double value, int fromIdx, int toIdx, double[] factors) {
        // Convert to base unit first, then to target
        double inBase = value * factors[fromIdx];
        return inBase / factors[toIdx];
    }

    // ─── Temperature Conversion ───────────────────────────────────────────────
    private double convertTemperature(double value, int fromIdx, int toIdx) {
        // 0=Celsius, 1=Fahrenheit, 2=Kelvin
        // Convert to Celsius first
        double celsius;
        switch (fromIdx) {
            case 0: celsius = value; break;
            case 1: celsius = (value - 32.0) * 5.0 / 9.0; break;
            case 2: celsius = value - 273.15; break;
            default: celsius = value;
        }
        // Convert from Celsius to target
        switch (toIdx) {
            case 0: return celsius;
            case 1: return celsius * 9.0 / 5.0 + 32.0;
            case 2: return celsius + 273.15;
            default: return celsius;
        }
    }

    // ─── Formula Builders ─────────────────────────────────────────────────────
    private String buildLinearFormula(String from, String to, double fromFactor, double toFactor) {
        double multiplier = fromFactor / toFactor;
        String mult = formatNumber(multiplier);
        return "1 " + from + " = " + mult + " " + to;
    }

    private String buildTempFormula(int fromIdx, int toIdx) {
        String[] names = {"°C", "°F", "K"};
        if (fromIdx == toIdx) return "Same unit — no conversion needed";
        if (fromIdx == 0 && toIdx == 1) return "°F = (°C × 9/5) + 32";
        if (fromIdx == 0 && toIdx == 2) return "K = °C + 273.15";
        if (fromIdx == 1 && toIdx == 0) return "°C = (°F − 32) × 5/9";
        if (fromIdx == 1 && toIdx == 2) return "K = (°F − 32) × 5/9 + 273.15";
        if (fromIdx == 2 && toIdx == 0) return "°C = K − 273.15";
        if (fromIdx == 2 && toIdx == 1) return "°F = (K − 273.15) × 9/5 + 32";
        return names[fromIdx] + " → " + names[toIdx];
    }

    // ─── Display Result ───────────────────────────────────────────────────────
    private void displayResult(double input, String fromUnit, double result, String toUnit, String formula) {
        String resultStr = formatNumber(result);
        tvResult.setText(resultStr);
        tvResultUnit.setText(toUnit);
        tvFormula.setText(formula);

        // Animate result card
        View resultCard = findViewById(R.id.resultCard);
        resultCard.setVisibility(View.VISIBLE);
        resultCard.startAnimation(AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left));
    }

    private void resetResult() {
        View resultCard = findViewById(R.id.resultCard);
        resultCard.setVisibility(View.INVISIBLE);
        tvResult.setText("—");
        tvResultUnit.setText("");
        tvFormula.setText("");
    }

    // ─── Formatting Helper ────────────────────────────────────────────────────
    private String formatNumber(double value) {
        if (Double.isInfinite(value) || Double.isNaN(value)) return "Error";
        if (value == 0) return "0";
        if (Math.abs(value) >= 1e9 || (Math.abs(value) < 1e-4 && value != 0)) {
            return String.format("%.6e", value);
        }
        // Remove unnecessary trailing zeros
        String formatted = String.format("%.8f", value);
        formatted = formatted.replaceAll("0*$", "").replaceAll("\\.$", "");
        return formatted;
    }
}
