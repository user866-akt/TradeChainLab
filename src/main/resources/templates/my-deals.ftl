<#include "layout.ftl">
<@layout title="My Deals">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <h1 style="color: var(--white); margin-bottom: 8px;">My Deals</h1>
                <p style="color: var(--text-secondary);">Track all your exchange deals and their status</p>
            </div>

            <#if deals?? && deals?has_content>
                <div class="table-wrapper">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Deal ID</th>
                            <th>Exchange</th>
                            <th>Partner</th>
                            <th>Role</th>
                            <th>Status</th>
                            <th>Date</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list deals as deal>
                            <tr>
                                <td style="font-weight: 600; color: var(--accent);">#${deal.id}</td>
                                <td>
                                    ${deal.sellAmount} ${deal.sellCurrency.code}
                                    <br>
                                    <small style="color: var(--text-secondary);">⟷ ${deal.buyAmount?string("0.########")} ${deal.buyCurrency.code}</small>
                                </td>
                                <td>
                                    <#if user?? && deal.buyer.id == user.id>
                                        ${deal.seller.username}
                                    <#else>
                                        ${deal.buyer.username}
                                    </#if>
                                </td>
                                <td>
                                    <#if user?? && deal.buyer.id == user.id>
                                        <span class="badge badge-info">Buyer</span>
                                    <#else>
                                        <span class="badge" style="background: rgba(102, 126, 234, 0.15); color: #667eea;">Seller</span>
                                    </#if>
                                </td>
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
                                    <#if deal.createdAt??>
                                        ${deal.createdAt.toLocalDate()}
                                    </#if>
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
                    <div style="font-size: 64px; margin-bottom: 20px;">🤝</div>
                    <h3 style="color: var(--white); margin-bottom: 12px;">No deals yet</h3>
                    <p style="color: var(--text-secondary); margin-bottom: 24px;">Start by browsing and responding to exchange offers</p>
                    <a href="/orders" class="btn btn-primary btn-large">Browse Offers →</a>
                </div>
            </#if>

            <div style="display: flex; gap: 16px; margin-top: 32px;">
                <a href="/orders" class="btn btn-outline">← Browse Orders</a>
                <a href="/orders/new" class="btn btn-primary">+ Create Offer</a>
            </div>
        </div>
    </div>
</@layout>