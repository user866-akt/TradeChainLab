<#include "layout.ftl">
<@layout title="All Deals">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">All Deals</h1>
                        <p style="color: var(--text-secondary);">${deals?size} deals in system</p>
                    </div>
                    <a href="/admin" class="btn btn-outline">← Dashboard</a>
                </div>
            </div>

            <div class="filter-bar" style="margin-bottom: 24px;">
                <a href="/admin/deals" class="filter-btn <#if !selectedStatus?? || selectedStatus == ''>active</#if>">All</a>
                <a href="/admin/deals?status=AWAITING_PARTIES" class="filter-btn <#if selectedStatus?? && selectedStatus == 'AWAITING_PARTIES'>active</#if>">Awaiting</a>
                <a href="/admin/deals?status=READY_FOR_EXCHANGE" class="filter-btn <#if selectedStatus?? && selectedStatus == 'READY_FOR_EXCHANGE'>active</#if>">Ready</a>
                <a href="/admin/deals?status=COMPLETED" class="filter-btn <#if selectedStatus?? && selectedStatus == 'COMPLETED'>active</#if>">Completed</a>
                <a href="/admin/deals?status=DISPUTED" class="filter-btn <#if selectedStatus?? && selectedStatus == 'DISPUTED'>active</#if>">Disputed</a>
                <a href="/admin/deals?status=CANCELLED" class="filter-btn <#if selectedStatus?? && selectedStatus == 'CANCELLED'>active</#if>">Cancelled</a>
            </div>

            <#if deals?? && deals?has_content>
                <div class="table-wrapper">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>ID</th>
                            <th>Buyer</th>
                            <th>Seller</th>
                            <th>Sell</th>
                            <th>Buy</th>
                            <th>Status</th>
                            <th>Created</th>
                            <th>Actions</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list deals as deal>
                            <tr>
                                <td style="color: var(--accent); font-weight: 600;">#${deal.id}</td>
                                <td style="color: var(--white);">${deal.buyer.username?html}</td>
                                <td style="color: var(--white);">${deal.seller.username?html}</td>
                                <td>${deal.sellAmount} ${deal.sellCurrency.code}</td>
                                <td>${deal.buyAmount?string("0.########")} ${deal.buyCurrency.code}</td>
                                <td>
                                    <#switch deal.status>
                                        <#case "COMPLETED">
                                            <span class="badge badge-success">✓ Completed</span>
                                            <#break>
                                        <#case "AWAITING_PARTIES">
                                        <#case "AWAITING_BUYER">
                                        <#case "AWAITING_SELLER">
                                            <span class="badge badge-warning">⏳ In Progress</span>
                                            <#break>
                                        <#case "READY_FOR_EXCHANGE">
                                            <span class="badge badge-info">⟷ Exchanging</span>
                                            <#break>
                                        <#case "DISPUTED">
                                            <span class="badge badge-danger">🚨 Disputed</span>
                                            <#break>
                                        <#case "CANCELLED">
                                            <span class="badge" style="background: rgba(229,229,229,0.1); color: var(--text-muted);">Cancelled</span>
                                            <#break>
                                        <#default>
                                            <span class="badge">${deal.status}</span>
                                    </#switch>
                                </td>
                                <td style="font-size: 13px; color: var(--text-secondary);">
                                    <@formatDateTime deal.createdAt />
                                </td>
                                <td>
                                    <a href="/deals/${deal.id}" class="btn btn-primary" style="padding: 6px 14px; font-size: 12px;">View</a>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 60px 20px;">
                    <div style="font-size: 48px; margin-bottom: 16px;">📋</div>
                    <p style="color: var(--text-secondary);">No deals found</p>
                </div>
            </#if>
        </div>
    </div>
</@layout>