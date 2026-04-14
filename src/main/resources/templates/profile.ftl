<#include "layout.ftl">
<@layout title="My Profile">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">My Profile</h1>
                        <p style="color: var(--text-secondary);">Manage your account settings</p>
                    </div>
                    <form action="/logout" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                        <button type="submit" class="btn-outline" style="padding: 12px 24px; font-size: 14px; color: var(--danger); border-color: var(--danger);">
                            🚪 Logout
                        </button>
                    </form>
                </div>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 2fr; gap: 32px;">
                <!-- Profile Info Card -->
                <div class="card">
                    <div style="text-align: center; margin-bottom: 24px;">
                        <div style="width: 80px; height: 80px; background: var(--accent); border-radius: 50%; display: flex; align-items: center; justify-content: center; margin: 0 auto 16px;">
                            <span style="font-size: 36px; color: var(--black); font-weight: 600;">${username?substring(0,1)?upper_case}</span>
                        </div>
                        <h3 style="color: var(--white); margin-bottom: 4px;">${username}</h3>
                        <p style="color: var(--text-secondary);">${email}</p>

                        <div style="margin-top: 16px;">
                            <#if emailConfirmed?? && emailConfirmed>
                                <span class="badge badge-success">✓ Email Verified</span>
                            <#else>
                                <span class="badge badge-warning">⚠️ Not Verified</span>
                            </#if>
                        </div>
                    </div>

                    <hr style="margin: 24px 0;">

                    <div style="margin-bottom: 20px;">
                        <div style="color: var(--text-secondary); font-size: 14px; margin-bottom: 4px;">Account Type</div>
                        <div style="color: var(--white); font-weight: 600;">${role!"User"}</div>
                    </div>

                    <div style="margin-bottom: 20px;">
                        <div style="color: var(--text-secondary); font-size: 14px; margin-bottom: 4px;">Member Since</div>
                        <div style="color: var(--white); font-weight: 600;">
                            <#if createdAt??>
                                <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                ${months[createdAt.monthValue - 1]} ${createdAt.dayOfMonth}, ${createdAt.year}
                            <#else>
                                N/A
                            </#if>
                        </div>
                    </div>

                    <#if !emailConfirmed>
                        <form action="/profile/resend-confirmation" method="post" style="margin-top: 24px;">
                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                            <button type="submit" class="btn btn-outline" style="width: 100%;">📧 Resend Verification Email</button>
                        </form>
                    </#if>
                </div>

                <!-- Edit Profile Form -->
                <div class="card">
                    <h2 style="color: var(--white); margin-bottom: 24px;">Edit Profile</h2>

                    <#if success??>
                        <div class="alert alert-success">
                            <span>✅</span>
                            <span>${success}</span>
                        </div>
                    </#if>
                    <#if error??>
                        <div class="alert alert-error">
                            <span>⚠️</span>
                            <span>${error}</span>
                        </div>
                    </#if>

                    <form action="/profile/update" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                        <div class="form-group">
                            <label for="username">👤 Username</label>
                            <input type="text"
                                   id="username"
                                   name="username"
                                   class="form-control"
                                   value="${updateProfileDto.username!username}"
                                   required
                                   minlength="3"
                                   maxlength="50">
                        </div>

                        <div class="form-group">
                            <label for="email">📧 Email</label>
                            <input type="email"
                                   id="email"
                                   name="email"
                                   class="form-control"
                                   value="${updateProfileDto.email!email}"
                                   required>
                        </div>

                        <hr style="margin: 32px 0;">

                        <h3 style="color: var(--white); margin-bottom: 20px;">Change Password</h3>
                        <p style="color: var(--text-secondary); font-size: 14px; margin-bottom: 20px;">Leave blank to keep current password</p>

                        <div class="form-group">
                            <label for="currentPassword">🔐 Current Password</label>
                            <input type="password"
                                   id="currentPassword"
                                   name="currentPassword"
                                   class="form-control"
                                   placeholder="Enter current password">
                        </div>

                        <div class="form-group">
                            <label for="newPassword">🔒 New Password</label>
                            <input type="password"
                                   id="newPassword"
                                   name="newPassword"
                                   class="form-control"
                                   placeholder="Enter new password"
                                   minlength="6">
                        </div>

                        <div class="form-group">
                            <label for="confirmNewPassword">✓ Confirm New Password</label>
                            <input type="password"
                                   id="confirmNewPassword"
                                   name="confirmNewPassword"
                                   class="form-control"
                                   placeholder="Confirm new password">
                        </div>

                        <div style="display: flex; gap: 16px; margin-top: 32px;">
                            <button type="submit" class="btn btn-primary" style="flex: 1;">💾 Save Changes</button>
                            <a href="/dashboard" class="btn btn-outline">Cancel</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</@layout>