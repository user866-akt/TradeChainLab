<#include "layout.ftl">
<@layout title="Manage Currencies">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">Manage Currencies</h1>
                        <p style="color: var(--text-secondary);">${currencies?size} currencies in system</p>
                    </div>
                    <div style="display: flex; gap: 12px;">
                        <a href="/admin/currencies/new" class="btn btn-primary">+ Add Currency</a>
                        <a href="/admin" class="btn btn-outline">← Dashboard</a>
                    </div>
                </div>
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

            <#if currencies?? && currencies?has_content>
                <div class="table-wrapper">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Code</th>
                            <th>Name</th>
                            <th>Type</th>
                            <th>Min Amount</th>
                            <th>Icon</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list currencies as c>
                            <tr>
                                <td style="color: var(--accent); font-weight: 600;">#${c.id}</td>
                                <td style="color: var(--white); font-weight: 600;">${c.code?html}</td>
                                <td style="color: var(--white);">${c.name?html}</td>
                                <td>
                                    <#if c.crypto>
                                        <span class="badge badge-info">CRYPTO</span>
                                    <#else>
                                        <span class="badge badge-success">FIAT</span>
                                    </#if>
                                </td>
                                <td style="color: var(--text-secondary);">${c.minAmount}</td>
                                <td>
                                    <#if c.iconUrl??>
                                        <img src="${c.iconUrl}" alt="${c.code?html}" style="width: 28px; height: 28px; border-radius: 4px;">
                                    <#else>
                                        <span style="color: var(--text-muted);">-</span>
                                    </#if>
                                </td>
                                <td>
                                    <div style="display: flex; gap: 8px;">
                                        <a href="/admin/currencies/${c.id}/edit" class="btn btn-outline" style="padding: 6px 14px; font-size: 12px;">Edit</a>
                                        <form action="/admin/currencies/${c.id}/delete" method="post" onsubmit="return confirm('Delete ${c.code?html}?')" style="margin: 0;">
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            <button type="submit" class="btn btn-outline" style="padding: 6px 14px; font-size: 12px; color: var(--danger); border-color: var(--danger);">Delete</button>
                                        </form>
                                    </div>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 60px 20px;">
                    <div style="font-size: 48px; margin-bottom: 16px;">💱</div>
                    <p style="color: var(--text-secondary);">No currencies configured</p>
                </div>
            </#if>
        </div>
    </div>
</@layout>