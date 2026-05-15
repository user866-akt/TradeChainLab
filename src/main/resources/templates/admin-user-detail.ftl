<#include "layout.ftl">
<@layout title="User Details">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px; max-width: 800px; margin-left: auto; margin-right: auto;">
                <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 32px;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 4px;">
                            ${targetUser.username?html}
                            <#if targetUser.admin>
                                <span class="badge badge-warning" style="margin-left: 8px;">ADMIN</span>
                            </#if>
                        </h1>
                        <p style="color: var(--text-secondary);">User #${targetUser.id}</p>
                    </div>
                    <a href="/admin/users" class="btn btn-outline">← Back</a>
                </div>

                <#if success??>
                    <div class="alert alert-success fade-in" style="margin-bottom: 24px;">
                        <span>✅</span>
                        <span>${success?html}</span>
                    </div>
                </#if>
                <#if error??>
                    <div class="alert alert-error fade-in" style="margin-bottom: 24px;">
                        <span>⚠️</span>
                        <span>${error?html}</span>
                    </div>
                </#if>

                <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 24px; margin-bottom: 32px;">
                    <div style="padding: 20px; background: var(--background); border-radius: var(--border-radius-sm);">
                        <div style="color: var(--text-secondary); font-size: 13px; margin-bottom: 16px;">Account Info</div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Username</span><br>
                            <span style="color: var(--white); font-weight: 600;">${targetUser.username?html}</span>
                        </div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Email</span><br>
                            <span style="color: var(--white);">${targetUser.email?html}</span>
                        </div>
                        <div style="margin-bottom: 12px;">
                            <span style="color: var(--text-muted); font-size: 12px;">Role</span><br>
                            <span style="color: var(--white); font-weight: 600;">
                                <#if targetUser.admin>ADMIN<#else>USER</#if>
                            </span>
                        </div>
                        <div>
                            <span style="color: var(--text-muted); font-size: 12px;">Registered</span><br>
                            <span style="color: var(--white);"><@formatDate targetUser.createdAt /></span>
                        </div>
                    </div>

                    <div style="padding: 20px; background: var(--background); border-radius: var(--border-radius-sm);">
                        <div style="color: var(--text-secondary); font-size: 13px; margin-bottom: 16px;">Status</div>
                        <div style="margin-bottom: 12px;">
                            <#if targetUser.locked>
                                <span class="badge badge-danger" style="font-size: 14px;">🔒 Locked</span>
                            <#else>
                                <span class="badge badge-success" style="font-size: 14px;">✓ Active</span>
                            </#if>
                        </div>
                        <div style="margin-bottom: 12px;">
                            <#if targetUser.emailConfirmed>
                                <span class="badge badge-success" style="font-size: 14px;">✓ Email Verified</span>
                            <#else>
                                <span class="badge badge-warning" style="font-size: 14px;">⚠ Email Not Verified</span>
                            </#if>
                        </div>
                    </div>
                </div>

                <#if !targetUser.admin || targetUser.id != user.id>
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 24px;">
                        <div class="card" style="padding: 24px;">
                            <h3 style="color: var(--white); margin-bottom: 16px;">
                                <#if targetUser.locked>🔓 Unlock<#else>🔒 Lock</#if> Account
                            </h3>
                            <p style="color: var(--text-secondary); font-size: 14px; margin-bottom: 16px;">
                                <#if targetUser.locked>
                                    This user is currently locked. Unlock to restore access.
                                <#else>
                                    Lock this account to prevent login and trading.
                                </#if>
                            </p>
                            <form action="/admin/users/${targetUser.id}/toggle-lock" method="post">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                <button type="submit" class="btn btn-outline" style="width: 100%; <#if targetUser.locked>color: var(--success); border-color: var(--success);<#else>color: var(--danger); border-color: var(--danger);</#if>">
                                    <#if targetUser.locked>🔓 Unlock Account<#else>🔒 Lock Account</#if>
                                </button>
                            </form>
                        </div>

                        <div class="card" style="padding: 24px;">
                            <h3 style="color: var(--white); margin-bottom: 16px;">Change Role</h3>
                            <p style="color: var(--text-secondary); font-size: 14px; margin-bottom: 16px;">
                                Current: <#if targetUser.admin>ADMIN<#else>USER</#if>
                            </p>
                            <form action="/admin/users/${targetUser.id}/change-role" method="post">
                                <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                <div class="form-group">
                                    <select name="role" class="form-control">
                                        <option value="USER" <#if !targetUser.admin>selected</#if>>USER</option>
                                        <option value="ADMIN" <#if targetUser.admin>selected</#if>>ADMIN</option>
                                    </select>
                                </div>
                                <button type="submit" class="btn btn-primary" style="width: 100%;">Change Role</button>
                            </form>
                        </div>
                    </div>
                <#else>
                    <div class="card" style="padding: 24px; text-align: center;">
                        <p style="color: var(--text-secondary);">You cannot modify your own admin account.</p>
                    </div>
                </#if>
            </div>
        </div>
    </div>
</@layout>