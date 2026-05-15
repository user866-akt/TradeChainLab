<#include "layout.ftl">
<@layout title="Sign In">
    <div class="auth-container" style="min-height: calc(100vh - 200px); display: flex; align-items: center; justify-content: center; padding: 40px 20px;">
        <div class="card" style="max-width: 480px; width: 100%;">
            <div class="auth-switcher" style="display: flex; gap: 8px; margin-bottom: 32px; background: var(--background); padding: 8px; border-radius: 40px;">
                <button class="auth-switch-btn active" data-mode="login" onclick="switchAuth('login')"
                        style="flex: 1; padding: 12px; border: none; background: transparent; border-radius: 32px; font-weight: 600; cursor: pointer; transition: var(--transition);">
                    Sign In
                </button>
                <button class="auth-switch-btn" data-mode="register" onclick="switchAuth('register')"
                        style="flex: 1; padding: 12px; border: none; background: transparent; border-radius: 32px; font-weight: 600; cursor: pointer; transition: var(--transition);">
                    Create Account
                </button>
            </div>

            <!-- Login Panel -->
            <div id="login-panel" class="auth-panel active">
                <div class="card-header">
                    <h2 class="card-title">Welcome back! 👋</h2>
                    <p class="card-subtitle">Sign in to continue trading</p>
                </div>

                <#if RequestParameters.error??>
                    <div class="alert alert-error">
                        <span>⚠️</span>
                        <span>Invalid username/email or password</span>
                    </div>
                </#if>
                <#if RequestParameters.logout??>
                    <div class="alert alert-success">
                        <span>✅</span>
                        <span>You have been successfully logged out</span>
                    </div>
                </#if>
                <#if RequestParameters.registered??>
                    <div class="alert alert-success">
                        <span>📧</span>
                        <span>Registration successful! Please check your email to confirm your account.</span>
                    </div>
                </#if>

                <form action="/login" method="post">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                    <div class="form-group">
                        <label for="username">👤 Username or Email</label>
                        <input type="text"
                               id="username"
                               name="username"
                               class="form-control"
                               required
                               placeholder="Enter your username or email"
                               autocomplete="username">
                    </div>

                    <div class="form-group">
                        <label for="password">🔒 Password</label>
                        <input type="password"
                               id="password"
                               name="password"
                               class="form-control"
                               required
                               placeholder="Enter your password"
                               autocomplete="current-password">
                    </div>

                    <div style="display: flex; justify-content: space-between; align-items: center; margin: 20px 0;">
                        <label style="display: flex; align-items: center; gap: 8px; cursor: pointer;">
                            <input type="checkbox" name="remember-me"> Remember me
                        </label>
                        <a href="/forgot-password" style="color: var(--accent); text-decoration: none; font-weight: 500;">Forgot password?</a>
                    </div>

                    <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In →</button>
                </form>

                <div style="text-align: center; margin-top: 24px;">
                    <p style="color: var(--text-secondary);">
                        Don't have an account?
                        <a href="#" onclick="switchAuth('register'); return false;" style="color: var(--accent); text-decoration: none; font-weight: 600;">Create one</a>
                    </p>
                </div>
            </div>

            <!-- Register Panel -->
            <div id="register-panel" class="auth-panel" style="display: none;">
                <div class="card-header">
                    <h2 class="card-title">Create Account 🚀</h2>
                    <p class="card-subtitle">Start trading in minutes</p>
                </div>

                <#if registerError??>
                    <div class="alert alert-error">
                        <span>⚠️</span>
                        <span>${registerError?html}</span>
                    </div>
                </#if>

                <form action="/register" method="post" id="registerForm">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                    <div class="form-group">
                        <label for="reg-username">👤 Username</label>
                        <input type="text"
                               id="reg-username"
                               name="username"
                               class="form-control"
                               value="${(user.username)!''}"
                               required
                               placeholder="Choose a username"
                               minlength="3"
                               maxlength="50"
                               autocomplete="username">
                        <small style="color: var(--text-secondary); font-size: 12px; margin-top: 4px; display: block;">3-50 characters</small>
                    </div>

                    <div class="form-group">
                        <label for="reg-email">📧 Email</label>
                        <input type="email"
                               id="reg-email"
                               name="email"
                               class="form-control"
                               value="${(user.email)!''}"
                               required
                               placeholder="Enter your email"
                               autocomplete="email">
                    </div>

                    <div class="form-group">
                        <label for="reg-password">🔒 Password</label>
                        <input type="password"
                               id="reg-password"
                               name="password"
                               class="form-control"
                               required
                               placeholder="Create a password"
                               minlength="6"
                               autocomplete="new-password">
                        <small style="color: var(--text-secondary); font-size: 12px; margin-top: 4px; display: block;">Minimum 6 characters</small>
                    </div>

                    <div class="form-group">
                        <label for="confirmPassword">✓ Confirm Password</label>
                        <input type="password"
                               id="confirmPassword"
                               name="confirmPassword"
                               class="form-control"
                               required
                               placeholder="Confirm your password"
                               autocomplete="new-password">
                        <div id="passwordMatch" style="margin-top: 4px; font-size: 12px;"></div>
                    </div>

                    <div class="form-group">
                        <label style="display: flex; align-items: flex-start; gap: 8px; cursor: pointer;">
                            <input type="checkbox" required style="margin-top: 2px;">
                            <span style="font-weight: normal;">I agree to the <a href="/terms" target="_blank" style="color: var(--accent);">Terms of Service</a> and <a href="/privacy" target="_blank" style="color: var(--accent);">Privacy Policy</a></span>
                        </label>
                    </div>

                    <button type="submit" class="btn btn-primary" style="width: 100%;">Create Account →</button>
                </form>

                <div style="text-align: center; margin-top: 24px;">
                    <p style="color: var(--text-secondary);">
                        Already have an account?
                        <a href="#" onclick="switchAuth('login'); return false;" style="color: var(--accent); text-decoration: none; font-weight: 600;">Sign in</a>
                    </p>
                </div>
            </div>
        </div>
    </div>

    <style>
        .auth-switch-btn.active {
            background: var(--white) !important;
            color: var(--accent) !important;
            box-shadow: var(--shadow-sm);
        }

        .auth-switch-btn {
            color: var(--text-secondary);
        }

        .auth-switch-btn:hover {
            color: var(--white);
        }

        #passwordMatch.success {
            color: var(--success);
        }

        #passwordMatch.error {
            color: var(--danger);
        }
    </style>

    <script>
        function switchAuth(mode) {
            const loginPanel = document.getElementById('login-panel');
            const registerPanel = document.getElementById('register-panel');
            const loginBtn = document.querySelector('.auth-switch-btn[data-mode="login"]');
            const registerBtn = document.querySelector('.auth-switch-btn[data-mode="register"]');

            if (mode === 'login') {
                loginPanel.style.display = 'block';
                registerPanel.style.display = 'none';
                loginBtn.classList.add('active');
                registerBtn.classList.remove('active');
            } else {
                loginPanel.style.display = 'none';
                registerPanel.style.display = 'block';
                loginBtn.classList.remove('active');
                registerBtn.classList.add('active');
            }
        }

        document.addEventListener('DOMContentLoaded', function() {
            const password = document.getElementById('reg-password');
            const confirmPassword = document.getElementById('confirmPassword');
            const matchMessage = document.getElementById('passwordMatch');

            function validatePasswordMatch() {
                if (confirmPassword.value) {
                    if (password.value === confirmPassword.value) {
                        matchMessage.textContent = '✓ Passwords match';
                        matchMessage.className = 'success';
                    } else {
                        matchMessage.textContent = '✗ Passwords do not match';
                        matchMessage.className = 'error';
                    }
                } else {
                    matchMessage.textContent = '';
                }
            }

            if (password && confirmPassword) {
                password.addEventListener('input', validatePasswordMatch);
                confirmPassword.addEventListener('input', validatePasswordMatch);
            }

            const urlParams = new URLSearchParams(window.location.search);
            var hasRegisterError = ${(registerError??)?string('true', 'false')};

            if (urlParams.has('register') || hasRegisterError) {
                switchAuth('register');
            }
        });
    </script>
</@layout>