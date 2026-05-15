<#include "layout.ftl">
<@layout title="Manage Disputes">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">Disputes</h1>
                        <p style="color: var(--text-secondary);">${disputes?size} total disputes</p>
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

            <#if disputes?? && disputes?has_content>
                <div class="table-wrapper">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Deal</th>
                            <th>Opened By</th>
                            <th>Reason</th>
                            <th>Status</th>
                            <th>Created</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list disputes as dispute>
                            <tr>
                                <td style="color: var(--accent); font-weight: 600;">#${dispute.id}</td>
                                <td>
                                    <a href="/deals/${dispute.deal.id}" style="color: var(--accent);">Deal #${dispute.deal.id}</a>
                                </td>
                                <td style="color: var(--white);">${dispute.openedBy.username?html}</td>
                                <td style="max-width: 250px;">
                                    <span style="color: var(--text-secondary); font-size: 13px;">
                                        ${dispute.reason?substring(0, (dispute.reason?length < 100)?then(dispute.reason?length, 100))}<#if dispute.reason?length gt 100>...</#if>
                                    </span>
                                </td>
                                <td>
                                    <#if dispute.open>
                                        <span class="badge badge-danger">OPEN</span>
                                    <#elseif dispute.resolvedInFavorBuyer>
                                        <span class="badge badge-info">For Buyer</span>
                                    <#elseif dispute.resolvedInFavorSeller>
                                        <span class="badge badge-success">For Seller</span>
                                    <#else>
                                        <span class="badge">Closed</span>
                                    </#if>
                                </td>
                                <td style="font-size: 13px; color: var(--text-secondary);">
                                    <@formatDateTime dispute.createdAt />
                                </td>
                                <td>
                                    <a href="/admin/disputes/${dispute.id}" class="btn btn-primary" style="padding: 6px 14px; font-size: 12px;">
                                        <#if dispute.open>Resolve<#else>View</#if>
                                    </a>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 60px 20px;">
                    <div style="font-size: 48px; margin-bottom: 16px;">🎉</div>
                    <p style="color: var(--text-secondary);">No disputes found</p>
                </div>
            </#if>
        </div>
    </div>
</@layout>