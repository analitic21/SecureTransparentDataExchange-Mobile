package com.idlogichain.secureexchangeapp.activities;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

import com.idlogichain.secureexchangeapp.R;
import com.idlogichain.secureexchangeapp.models.Address;
import com.idlogichain.secureexchangeapp.models.City;
import com.idlogichain.secureexchangeapp.models.Country;
import com.idlogichain.secureexchangeapp.models.PostalCode;
import com.idlogichain.secureexchangeapp.models.RegisterUserRequest;
import com.idlogichain.secureexchangeapp.network.ApiClient;
import com.idlogichain.secureexchangeapp.network.ApiService;
import com.idlogichain.secureexchangeapp.utils.Logger;
import com.idlogichain.secureexchangeapp.utils.UiUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegistrationActivity extends AppCompatActivity {

    private EditText username;
    private EditText email;
    private EditText password;
    private EditText name;
    private EditText lastName;
    private EditText phone;
    private EditText dateOfBirth;

    private Spinner userTypeSpinner;
    private Spinner countrySpinner;
    private Spinner citySpinner;
    private Spinner postalSpinner;
    private Spinner addressSpinner;

    private LinearLayout individualBlock;
    private LinearLayout legalBlock;

    private EditText companyName;
    private EditText taxId;
    private EditText registrationNumber;
    private EditText contactPerson;
    private EditText contactPosition;

    private EditText manualCountry;
    private EditText manualCity;
    private EditText manualPostal;
    private EditText manualAddress;

    private Button registerBtn;

    private ApiService apiService;

    private List<Country> countries = new ArrayList<>();
    private List<City> cities = new ArrayList<>();
    private List<PostalCode> postalCodes = new ArrayList<>();
    private List<Address> addresses = new ArrayList<>();

    private Integer selectedCountryId = null;
    private Integer selectedCityId = null;
    private Integer selectedPostalId = null;
    private Integer selectedAddressId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        // register is public
        apiService = ApiClient.getPublicClient().create(ApiService.class);

        bindViews();
        setupUserTypeSpinner();
        setupLocationSpinners();
        setupRegisterButton();
        setupDatePicker();
        loadCountries();
    }

    private void bindViews() {
        username = findViewById(R.id.username);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        name = findViewById(R.id.name);
        lastName = findViewById(R.id.lastName);
        phone = findViewById(R.id.phone);
        dateOfBirth = findViewById(R.id.dateOfBirth);

        userTypeSpinner = findViewById(R.id.userTypeSpinner);

        countrySpinner = findViewById(R.id.countrySpinner);
        citySpinner = findViewById(R.id.citySpinner);
        postalSpinner = findViewById(R.id.postalSpinner);
        addressSpinner = findViewById(R.id.addressSpinner);

        individualBlock = findViewById(R.id.individualBlock);
        legalBlock = findViewById(R.id.legalBlock);

        companyName = findViewById(R.id.companyName);
        taxId = findViewById(R.id.taxId);
        registrationNumber = findViewById(R.id.registrationNumber);
        contactPerson = findViewById(R.id.contactPerson);
        contactPosition = findViewById(R.id.contactPosition);

        manualCountry = findViewById(R.id.manualCountry);
        manualCity = findViewById(R.id.manualCity);
        manualPostal = findViewById(R.id.manualPostal);
        manualAddress = findViewById(R.id.manualAddress);

        registerBtn = findViewById(R.id.registerBtn);
    }

    private void setupUserTypeSpinner() {
        List<String> userTypes = new ArrayList<>();
        userTypes.add("Individual");
        userTypes.add("Legal Entity");

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                userTypes
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        userTypeSpinner.setAdapter(adapter);

        userTypeSpinner.setSelection(0);
        toggleUserType(0);

        userTypeSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                toggleUserType(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void setupDatePicker() {
        dateOfBirth.setOnClickListener(v -> {
            Calendar calendar = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(
                    RegistrationActivity.this,
                    (view, year, month, dayOfMonth) -> {
                        String formattedDate = String.format(
                                Locale.getDefault(),
                                "%04d-%02d-%02d",
                                year,
                                month + 1,
                                dayOfMonth
                        );
                        dateOfBirth.setText(formattedDate);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            dialog.show();
        });
    }

    private void toggleUserType(int position) {
        boolean isIndividual = position == 0;

        individualBlock.setVisibility(isIndividual ? View.VISIBLE : View.GONE);
        legalBlock.setVisibility(isIndividual ? View.GONE : View.VISIBLE);

        name.setVisibility(isIndividual ? View.VISIBLE : View.GONE);
        lastName.setVisibility(isIndividual ? View.VISIBLE : View.GONE);
        dateOfBirth.setVisibility(isIndividual ? View.VISIBLE : View.GONE);
        phone.setVisibility(View.VISIBLE);
    }

    private void setupLocationSpinners() {
        countrySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (countries == null || countries.isEmpty() || position < 0 || position >= countries.size()) return;

                selectedCountryId = countries.get(position).id;
                selectedCityId = null;
                selectedPostalId = null;
                selectedAddressId = null;

                loadCities(selectedCountryId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        citySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (cities == null || cities.isEmpty() || position < 0 || position >= cities.size()) return;

                selectedCityId = cities.get(position).id;
                selectedPostalId = null;
                selectedAddressId = null;

                loadPostalCodes(selectedCityId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        postalSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (postalCodes == null || postalCodes.isEmpty() || position < 0 || position >= postalCodes.size()) return;

                selectedPostalId = postalCodes.get(position).id;
                selectedAddressId = null;

                loadAddresses(selectedPostalId);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        addressSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (addresses == null || addresses.isEmpty() || position < 0 || position >= addresses.size()) return;
                selectedAddressId = addresses.get(position).id;
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });
    }

    private void loadCountries() {
        apiService.getCountries().enqueue(new Callback<List<Country>>() {
            @Override
            public void onResponse(Call<List<Country>> call, Response<List<Country>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    UiUtils.showError(RegistrationActivity.this, "Failed to load countries");
                    return;
                }

                countries = response.body();

                ArrayAdapter<Country> adapter = new ArrayAdapter<>(
                        RegistrationActivity.this,
                        android.R.layout.simple_spinner_item,
                        countries
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                countrySpinner.setAdapter(adapter);

                if (!countries.isEmpty()) {
                    selectedCountryId = countries.get(0).id;
                    loadCities(selectedCountryId);
                }
            }

            @Override
            public void onFailure(Call<List<Country>> call, Throwable t) {
                Logger.error("Country load error: " + t.getMessage());
                UiUtils.showError(RegistrationActivity.this, "Country load error");
            }
        });
    }

    private void loadCities(int countryId) {
        apiService.getCities(countryId).enqueue(new Callback<List<City>>() {
            @Override
            public void onResponse(Call<List<City>> call, Response<List<City>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    UiUtils.showError(RegistrationActivity.this, "Failed to load cities");
                    return;
                }

                cities = response.body();

                ArrayAdapter<City> adapter = new ArrayAdapter<>(
                        RegistrationActivity.this,
                        android.R.layout.simple_spinner_item,
                        cities
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                citySpinner.setAdapter(adapter);

                if (!cities.isEmpty()) {
                    selectedCityId = cities.get(0).id;
                    loadPostalCodes(selectedCityId);
                }
            }

            @Override
            public void onFailure(Call<List<City>> call, Throwable t) {
                Logger.error("City load error: " + t.getMessage());
                UiUtils.showError(RegistrationActivity.this, "City load error");
            }
        });
    }

    private void loadPostalCodes(int cityId) {
        apiService.getPostalCodes(cityId).enqueue(new Callback<List<PostalCode>>() {
            @Override
            public void onResponse(Call<List<PostalCode>> call, Response<List<PostalCode>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    UiUtils.showError(RegistrationActivity.this, "Failed to load postal codes");
                    return;
                }

                postalCodes = response.body();

                ArrayAdapter<PostalCode> adapter = new ArrayAdapter<>(
                        RegistrationActivity.this,
                        android.R.layout.simple_spinner_item,
                        postalCodes
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                postalSpinner.setAdapter(adapter);

                if (!postalCodes.isEmpty()) {
                    selectedPostalId = postalCodes.get(0).id;
                    loadAddresses(selectedPostalId);
                }
            }

            @Override
            public void onFailure(Call<List<PostalCode>> call, Throwable t) {
                Logger.error("Postal code load error: " + t.getMessage());
                UiUtils.showError(RegistrationActivity.this, "Postal code load error");
            }
        });
    }

    private void loadAddresses(int postalCodeId) {
        apiService.getAddresses(postalCodeId).enqueue(new Callback<List<Address>>() {
            @Override
            public void onResponse(Call<List<Address>> call, Response<List<Address>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    UiUtils.showError(RegistrationActivity.this, "Failed to load addresses");
                    return;
                }

                addresses = response.body();

                ArrayAdapter<Address> adapter = new ArrayAdapter<>(
                        RegistrationActivity.this,
                        android.R.layout.simple_spinner_item,
                        addresses
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                addressSpinner.setAdapter(adapter);

                if (!addresses.isEmpty()) {
                    selectedAddressId = addresses.get(0).id;
                }
            }

            @Override
            public void onFailure(Call<List<Address>> call, Throwable t) {
                Logger.error("Address load error: " + t.getMessage());
                UiUtils.showError(RegistrationActivity.this, "Address load error");
            }
        });
    }

    private void setupRegisterButton() {
        registerBtn.setOnClickListener(v -> register());
    }

    private void register() {
        RegisterUserRequest req = new RegisterUserRequest();

        req.username = getText(username);
        req.email = getText(email);
        req.password = getText(password);
        req.agreeToTerms = true;
        req.agreementVersion = "1.0";

        boolean isIndividual = userTypeSpinner.getSelectedItemPosition() == 0;
        req.userType = isIndividual ? 0 : 1;

        if (isIndividual) {
            req.name = getText(name);
            req.lastName = getText(lastName);
            req.phoneNumber = getText(phone);
            req.dateOfBirth = getText(dateOfBirth);

            req.countryId = selectedCountryId;
            req.cityId = selectedCityId;
            req.postalCodeId = selectedPostalId;
            req.addressId = selectedAddressId;

            if (!validateIndividual(req)) return;
        } else {
            req.name = "";
            req.lastName = "";

            req.companyName = getText(companyName);
            req.taxId = getText(taxId);
            req.registrationNumber = getText(registrationNumber);
            req.contactPerson = getText(contactPerson);
            req.contactPosition = getText(contactPosition);
            req.companyPhone = getText(phone);

            req.manualCountry = getText(manualCountry);
            req.manualCity = getText(manualCity);
            req.manualPostalCode = getText(manualPostal);
            req.manualAddress = getText(manualAddress);

            if (!validateLegalEntity(req)) return;
        }

        registerBtn.setEnabled(false);

        apiService.register(req).enqueue(new Callback<ResponseBody>() {
            @Override
            public void onResponse(Call<ResponseBody> call, Response<ResponseBody> response) {
                registerBtn.setEnabled(true);

                if (response.isSuccessful()) {
                    UiUtils.showToast(RegistrationActivity.this, "Registration successful");
                    finish();
                    return;
                }

                String errorMessage = "Registration failed: " + response.code();
                try {
                    if (response.errorBody() != null) {
                        errorMessage = response.errorBody().string();
                    }
                } catch (Exception e) {
                    Logger.error("Registration error parse failed: " + e.getMessage());
                }

                UiUtils.showError(RegistrationActivity.this, errorMessage);
            }

            @Override
            public void onFailure(Call<ResponseBody> call, Throwable t) {
                registerBtn.setEnabled(true);
                Logger.error("Registration error: " + t.getMessage());
                UiUtils.showError(RegistrationActivity.this, "Server error: " + t.getMessage());
            }
        });
    }

    private boolean validateIndividual(RegisterUserRequest req) {
        if (isEmpty(req.username)) {
            UiUtils.showToast(this, "Username is required");
            return false;
        }
        if (isEmpty(req.email)) {
            UiUtils.showToast(this, "Email is required");
            return false;
        }
        if (isEmpty(req.password)) {
            UiUtils.showToast(this, "Password is required");
            return false;
        }
        if (isEmpty(req.name)) {
            UiUtils.showToast(this, "First name is required");
            return false;
        }
        if (isEmpty(req.lastName)) {
            UiUtils.showToast(this, "Last name is required");
            return false;
        }
        if (isEmpty(req.phoneNumber)) {
            UiUtils.showToast(this, "Phone number is required");
            return false;
        }
        if (isEmpty(req.dateOfBirth)) {
            UiUtils.showToast(this, "Date of birth is required");
            return false;
        }
        if (req.countryId == null || req.cityId == null || req.postalCodeId == null || req.addressId == null) {
            UiUtils.showToast(this, "Country, city, postal code and address must be selected");
            return false;
        }
        return true;
    }

    private boolean validateLegalEntity(RegisterUserRequest req) {
        if (isEmpty(req.username)) {
            UiUtils.showToast(this, "Username is required");
            return false;
        }
        if (isEmpty(req.email)) {
            UiUtils.showToast(this, "Email is required");
            return false;
        }
        if (isEmpty(req.password)) {
            UiUtils.showToast(this, "Password is required");
            return false;
        }
        if (isEmpty(req.companyName)) {
            UiUtils.showToast(this, "Company name is required");
            return false;
        }
        if (isEmpty(req.taxId)) {
            UiUtils.showToast(this, "Tax ID is required");
            return false;
        }
        if (isEmpty(req.registrationNumber)) {
            UiUtils.showToast(this, "Registration number is required");
            return false;
        }
        if (isEmpty(req.contactPerson)) {
            UiUtils.showToast(this, "Contact person is required");
            return false;
        }
        if (isEmpty(req.contactPosition)) {
            UiUtils.showToast(this, "Contact position is required");
            return false;
        }
        if (isEmpty(req.companyPhone)) {
            UiUtils.showToast(this, "Company phone is required");
            return false;
        }
        if (isEmpty(req.manualCountry) || isEmpty(req.manualCity) ||
                isEmpty(req.manualPostalCode) || isEmpty(req.manualAddress)) {
            UiUtils.showToast(this, "All manual address fields are required");
            return false;
        }
        return true;
    }

    private String getText(EditText editText) {
        return editText.getText().toString().trim();
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}