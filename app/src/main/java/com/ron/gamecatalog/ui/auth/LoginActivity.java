package com.ron.gamecatalog.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ron.gamecatalog.BuildConfig;
import com.ron.gamecatalog.R;
import com.ron.gamecatalog.data.api.ApiService;
import com.ron.gamecatalog.data.api.RetrofitClient;
import com.ron.gamecatalog.data.model.ApiResponse;
import com.ron.gamecatalog.data.model.AuthResponse;
import com.ron.gamecatalog.ui.main.MainActivity;
import com.ron.gamecatalog.utils.Constants;
import com.ron.gamecatalog.utils.PreferenceManager;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * LoginActivity - Экран авторизации и регистрации
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText emailInput, passwordInput, usernameInput;
    private TextInputLayout usernameLayout;
    private MaterialButton authButton, googleSignInButton;
    private TextView authModeText, toggleAuthMode;
    private ProgressBar progressBar;

    private PreferenceManager preferenceManager;
    private ApiService apiService;
    private GoogleSignInClient googleSignInClient;

    private boolean isLoginMode = true; // true = Login, false = Register

    private final ActivityResultLauncher<Intent> googleSignInLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    handleGoogleSignInResult(task);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        initViews();
        setupGoogleSignIn();
        setupListeners();

        preferenceManager = new PreferenceManager(this);
        apiService = RetrofitClient.getInstance(this).getApiService();
    }

    private void initViews() {
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        usernameInput = findViewById(R.id.usernameInput);
        usernameLayout = findViewById(R.id.usernameLayout);
        authButton = findViewById(R.id.authButton);
        googleSignInButton = findViewById(R.id.googleSignInButton);
        authModeText = findViewById(R.id.authModeText);
        toggleAuthMode = findViewById(R.id.toggleAuthMode);
        progressBar = findViewById(R.id.progressBar);
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);
    }

    private void setupListeners() {
        authButton.setOnClickListener(v -> {
            if (isLoginMode) {
                performLogin();
            } else {
                performRegister();
            }
        });

        googleSignInButton.setOnClickListener(v -> signInWithGoogle());

        toggleAuthMode.setOnClickListener(v -> toggleAuthenticationMode());
    }

    private void performLogin() {
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (!validateLoginInput(email, password)) {
            return;
        }

        showLoading(true);

        ApiService.LoginRequest request = new ApiService.LoginRequest(email, password);
        apiService.login(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse authResponse = response.body().getData();
                    saveUserDataAndNavigate(authResponse);
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Login failed";
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void performRegister() {
        String email = emailInput.getText().toString().trim();
        String username = usernameInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (!validateRegisterInput(email, username, password)) {
            return;
        }

        showLoading(true);

        ApiService.RegisterRequest request = new ApiService.RegisterRequest(email, password, username);
        apiService.register(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse authResponse = response.body().getData();
                    saveUserDataAndNavigate(authResponse);
                } else {
                    String errorMsg = response.body() != null ? response.body().getMessage() : "Registration failed";
                    Toast.makeText(LoginActivity.this, errorMsg, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void signInWithGoogle() {
        Intent signInIntent = googleSignInClient.getSignInIntent();
        googleSignInLauncher.launch(signInIntent);
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> completedTask) {
        try {
            GoogleSignInAccount account = completedTask.getResult(ApiException.class);
            String idToken = account.getIdToken();

            if (idToken != null) {
                authenticateWithBackend(idToken);
            } else {
                Toast.makeText(this, "Failed to get ID token", Toast.LENGTH_SHORT).show();
            }
        } catch (ApiException e) {
            Toast.makeText(this, "Google sign in failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void authenticateWithBackend(String idToken) {
        showLoading(true);

        ApiService.GoogleLoginRequest request = new ApiService.GoogleLoginRequest(idToken);
        apiService.googleLogin(request).enqueue(new Callback<ApiResponse<AuthResponse>>() {
            @Override
            public void onResponse(Call<ApiResponse<AuthResponse>> call, Response<ApiResponse<AuthResponse>> response) {
                showLoading(false);
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    AuthResponse authResponse = response.body().getData();
                    saveUserDataAndNavigate(authResponse);
                } else {
                    Toast.makeText(LoginActivity.this, "Google authentication failed", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<AuthResponse>> call, Throwable t) {
                showLoading(false);
                Toast.makeText(LoginActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void saveUserDataAndNavigate(AuthResponse authResponse) {
        // Save JWT token and user data
        preferenceManager.saveToken(authResponse.getToken());
        preferenceManager.saveUser(authResponse.getUser());

        Toast.makeText(this, "Welcome, " + authResponse.getUser().getUsername() + "!", Toast.LENGTH_SHORT).show();

        // Navigate to main activity
        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void toggleAuthenticationMode() {
        isLoginMode = !isLoginMode;

        if (isLoginMode) {
            // Switch to Login mode
            authModeText.setText(R.string.login);
            authButton.setText(R.string.login);
            toggleAuthMode.setText(R.string.dont_have_account);
            usernameLayout.setVisibility(View.GONE);
        } else {
            // Switch to Register mode
            authModeText.setText(R.string.register);
            authButton.setText(R.string.register);
            toggleAuthMode.setText(R.string.already_have_account);
            usernameLayout.setVisibility(View.VISIBLE);
        }

        // Clear inputs
        emailInput.setText("");
        passwordInput.setText("");
        usernameInput.setText("");
    }

    private boolean validateLoginInput(String email, String password) {
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Email is required");
            emailInput.requestFocus();
            return false;
        }

        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Invalid email format");
            emailInput.requestFocus();
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Password is required");
            passwordInput.requestFocus();
            return false;
        }

        if (password.length() < 6) {
            passwordInput.setError("Password must be at least 6 characters");
            passwordInput.requestFocus();
            return false;
        }

        return true;
    }

    private boolean validateRegisterInput(String email, String username, String password) {
        if (!validateLoginInput(email, password)) {
            return false;
        }

        if (TextUtils.isEmpty(username)) {
            usernameInput.setError("Username is required");
            usernameInput.requestFocus();
            return false;
        }

        if (username.length() < 3) {
            usernameInput.setError("Username must be at least 3 characters");
            usernameInput.requestFocus();
            return false;
        }

        return true;
    }

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        authButton.setEnabled(!show);
        googleSignInButton.setEnabled(!show);
    }

    @Override
    public void onBackPressed() {
        // Prevent going back to splash screen
        finishAffinity();
    }
}
