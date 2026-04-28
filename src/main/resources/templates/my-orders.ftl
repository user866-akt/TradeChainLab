<#include "layout.ftl">
<@layout title="My Orders">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <div style="display: flex; justify-content: space-between; align-items: center;">
                    <div>
                        <h1 style="color: var(--white); margin-bottom: 8px;">My Orders</h1>
                        <p style="color: var(--text-secondary);">Manage your exchange offers</p>
                    </div>
                    <a href="/orders/new" class="btn btn-primary">+ Create New</a>
                </div>
            </div>

            <#if orders?? && orders?has_content>
                <div class="table-wrapper">
                    <table class="table">
                        <thead>
                        <tr>
                            <th>Order ID</th>
                            <th>Sell</th>
                            <th>Buy</th>
                            <th>Rate</th>
                            <th>Status</th>
                            <th>Created</th>
                            <th>Action</th>
                        </tr>
                        </thead>
                        <tbody>
                        <#list orders as order>
                            <tr>
                                <td style="font-weight: 600; color: var(--accent);">#${order.id}</td>
                                <td>
                                    ${order.sellAmount} ${order.sellCurrency.code}
                                </td>
                                <td>
                                    ${order.buyAmount?string("0.########")} ${order.buyCurrency.code}
                                </td>
                                <td>
                                    1 ${order.sellCurrency.code} ≈ ${(order.buyAmount / order.sellAmount)?string("0.########")} ${order.buyCurrency.code}
                                </td>
                                <td>
                                    <#switch order.status>
                                        <#case "ACTIVE">
                                            <span class="badge badge-success">Active</span>
                                            <#break>
                                        <#case "IN_DEAL">
                                            <span class="badge badge-info">In Deal</span>
                                            <#break>
                                        <#case "FILLED">
                                            <span class="badge badge-success">✓ Filled</span>
                                            <#break>
                                        <#case "CANCELLED">
                                            <span class="badge badge-danger">Cancelled</span>
                                            <#break>
                                        <#case "EXPIRED">
                                            <span class="badge badge-warning">Expired</span>
                                            <#break>
                                        <#default>
                                            <span class="badge">${order.status}</span>
                                    </#switch>
                                </td>
                                <td style="font-size: 13px; color: var(--text-secondary);">
                                    <#if order.createdAt??>
                                        ${order.createdAt.toLocalDate()}
                                    </#if>
                                </td>
                                <td>
                                    <#if order.active>
                                        <form action="/orders/${order.id}/cancel" method="post" style="display: inline;">
                                            <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>
                                            <button type="submit" class="btn btn-outline"
                                                    style="padding: 6px 14px; font-size: 12px; color: var(--danger); border-color: var(--danger);">
                                                Cancel
                                            </button>
                                        </form>
                                    </#if>
                                    <a href="/orders/${order.id}" class="btn btn-primary" style="padding: 6px 14px; font-size: 12px;">View</a>
                                </td>
                            </tr>
                        </#list>
                        </tbody>
                    </table>
                </div>
            <#else>
                <div class="card" style="text-align: center; padding: 60px 20px;">
                    <div style="font-size: 64px; margin-bottom: 20px;">📝</div>
                    <h3 style="color: var(--white); margin-bottom: 12px;">No orders created yet</h3>
                    <p style="color: var(--text-secondary); margin-bottom: 24px;">Create your first exchange offer to start trading</p>
                    <a href="/orders/new" class="btn btn-primary btn-large">+ Create Your First Offer</a>
                </div>
            </#if>

            <div style="display: flex; gap: 16px; margin-top: 32px;">
                <a href="/orders" class="btn btn-outline">← Browse Orders</a>
                <a href="/orders/new" class="btn btn-primary">+ New Order</a>
            </div>
        </div>
    </div>
</@layout>