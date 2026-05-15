<#include "layout.ftl">
<@layout title="Manage Users">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">Manage Users</h1>
                        <p style="color: var(--text-secondary);">${users?size} total users</p>
                    </div>
                    <a href="/admin" class="btn btn-outline">← Dashboard</a>
                </div>
            </div>

            <#if success??>
                <div class="alert alert-success fade-in" style="margin-bottom: 24px;">
                    <span>✅</span>
                    <span>${success}</span>
                </div>
            </#if>

            <div class="table-wrapper">
                <table class="table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Status</th>
                        <th>Registered</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody>
                    <#list users as u>
                        <tr>
                            <td style="color: var(--accent); font-weight: 600;">#${u.id}</td>
                            <td style="color: var(--white); font-weight: 500;">
                                ${u.username?html}
                                <#if u.id == user.id>
                                    <span style="color: var(--accent); font-size: 12px; margin-left: 4px;">(You)</span>
                                </#if>
                            </td>
                            <td style="color: var(--text-secondary);">${u.email?html}</td>
                            <td>
                                <#if u.admin>
                                    <span class="badge badge-warning">ADMIN</span>
                                <#else>
                                    <span class="badge badge-info">USER</span>
                                </#if>
                            </td>
                            <td>
                                <#if u.locked>
                                    <span class="badge badge-danger">🔒 Locked</span>
                                <#elseif !u.emailConfirmed>
                                    <span class="badge badge-warning">⚠ Unverified</span>
                                <#else>
                                    <span class="badge badge-success">✓ Active</span>
                                </#if>
                            </td>
                            <td style="font-size: 13px; color: var(--text-secondary);">
                                <@formatDate u.createdAt />
                            </td>
                            <td>
                                <a href="/admin/users/${u.id}" class="btn btn-primary" style="padding: 6px 14px; font-size: 12px;">View</a>
                            </td>
                        </tr>
                    </#list>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</@layout>