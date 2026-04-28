<#include "layout.ftl">
<@layout title="Transaction History">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <h1 style="color: var(--white); margin-bottom: 8px;">Transaction History</h1>
                <p style="color: var(--text-secondary);">All your deposits, trades, and operations</p>
            </div>

            <!-- Financial Transactions -->
            <div class="card" style="margin-bottom: 32px;">
                <h2 style="color: var(--white); margin-bottom: 24px;">💰 Transactions</h2>
                <#if transactions?? && transactions?has_content>
                    <div class="table-wrapper">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Type</th>
                                <th>Amount</th>
                                <th>Currency</th>
                                <th>Description</th>
                                <th>Date</th>
                            </tr>
                            </thead>
                            <tbody>
                            <#list transactions as tx>
                                <tr>
                                    <td>
                                        <#if tx.type.name() == "DEPOSIT">
                                            <span style="color: var(--success);">↓ Deposit</span>
                                        <#elseif tx.type.name() == "WITHDRAWAL">
                                            <span style="color: var(--danger);">↑ Withdrawal</span>
                                        <#elseif tx.type.name() == "TRADE_SELL">
                                            <span style="color: var(--warning);">↗ Trade Sell</span>
                                        <#elseif tx.type.name() == "TRADE_BUY">
                                            <span style="color: var(--info);">↘ Trade Buy</span>
                                        <#elseif tx.type.name() == "REFUND">
                                            <span style="color: var(--accent);">↺ Refund</span>
                                        <#elseif tx.type.name() == "ADMIN_ADJUST">
                                            <span style="color: var(--accent);">⚙ Admin</span>
                                        <#else>
                                            <span style="color: var(--text-secondary);">${tx.type}</span>
                                        </#if>
                                    </td>
                                    <td style="font-weight: 600; <#if tx.isIncoming()>color: var(--success);<#elseif tx.isOutgoing()>color: var(--danger);</#if>">
                                        ${tx.amount}
                                    </td>
                                    <td>
                                        <span class="badge <#if tx.currency.isCrypto()>badge-info<#else>badge-success</#if>">
                                            ${tx.currency.code}
                                        </span>
                                    </td>
                                    <td style="max-width: 300px;">
                                        <#if tx.description??>
                                            <span style="color: var(--text-secondary);">${tx.description}</span>
                                        <#else>
                                            <span style="color: var(--text-muted);">-</span>
                                        </#if>
                                    </td>
                                    <td style="font-size: 13px; color: var(--text-secondary);">
                                        <#if tx.createdAt??>
                                            <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                            ${months[tx.createdAt.monthValue - 1]} ${tx.createdAt.dayOfMonth}, ${tx.createdAt.hour}:${tx.createdAt.minute?string("00")}
                                        <#else>
                                            N/A
                                        </#if>
                                    </td>
                                </tr>
                            </#list>
                            </tbody>
                        </table>
                    </div>
                <#else>
                    <div style="text-align: center; padding: 40px 20px;">
                        <p style="color: var(--text-secondary);">No transactions yet</p>
                    </div>
                </#if>
            </div>

            <!-- Pending Deposit Requests -->
            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 32px;">
                <div class="card">
                    <h3 style="color: var(--warning); margin-bottom: 24px;">⏳ Pending Deposits</h3>
                    <#if pendingDeposits?? && pendingDeposits?has_content>
                        <div style="display: flex; flex-direction: column; gap: 16px;">
                            <#list pendingDeposits as deposit>
                                <div style="padding: 16px; background: var(--background); border-radius: var(--border-radius-sm);">
                                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                                        <span style="font-weight: 600; color: var(--white);">${deposit.amount} ${deposit.currency.code}</span>
                                        <span class="badge badge-warning">PENDING</span>
                                    </div>
                                    <div style="font-size: 14px; color: var(--text-secondary); margin-bottom: 8px;">
                                        Created:
                                        <#if deposit.createdAt??>
                                            <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                            ${months[deposit.createdAt.monthValue - 1]} ${deposit.createdAt.dayOfMonth}, ${deposit.createdAt.hour}:${deposit.createdAt.minute?string("00")}
                                        <#else>
                                            N/A
                                        </#if>
                                    </div>
                                    <div style="font-size: 13px; color: var(--accent);">
                                        📧 Check your email to confirm
                                    </div>
                                </div>
                            </#list>
                        </div>
                    <#else>
                        <div style="text-align: center; padding: 40px 20px;">
                            <p style="color: var(--text-secondary);">No pending deposits</p>
                        </div>
                    </#if>
                </div>

                <!-- Completed Deposit Requests -->
                <div class="card">
                    <h3 style="color: var(--success); margin-bottom: 24px;">✅ Completed Deposits</h3>
                    <#if completedDeposits?? && completedDeposits?has_content>
                        <div style="display: flex; flex-direction: column; gap: 16px;">
                            <#list completedDeposits as deposit>
                                <div style="padding: 16px; background: var(--background); border-radius: var(--border-radius-sm);">
                                    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px;">
                                        <span style="font-weight: 600; color: var(--white);">${deposit.amount} ${deposit.currency.code}</span>
                                        <#if deposit.status == "CONFIRMED">
                                            <span class="badge badge-success">CONFIRMED</span>
                                        <#elseif deposit.status == "REJECTED">
                                            <span class="badge badge-danger">REJECTED</span>
                                        <#elseif deposit.status == "EXPIRED">
                                            <span class="badge badge-warning">EXPIRED</span>
                                        <#else>
                                            <span class="badge">${deposit.status}</span>
                                        </#if>
                                    </div>
                                    <div style="font-size: 14px; color: var(--text-secondary);">
                                        Created:
                                        <#if deposit.createdAt??>
                                            <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                            ${months[deposit.createdAt.monthValue - 1]} ${deposit.createdAt.dayOfMonth}, ${deposit.createdAt.hour}:${deposit.createdAt.minute?string("00")}
                                        <#else>
                                            N/A
                                        </#if>
                                        <#if deposit.confirmedAt??>
                                            <br>Confirmed:
                                            <#assign months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"]>
                                            ${months[deposit.confirmedAt.monthValue - 1]} ${deposit.confirmedAt.dayOfMonth}, ${deposit.confirmedAt.hour}:${deposit.confirmedAt.minute?string("00")}
                                        </#if>
                                    </div>
                                </div>
                            </#list>
                        </div>
                    <#else>
                        <div style="text-align: center; padding: 40px 20px;">
                            <p style="color: var(--text-secondary);">No completed deposits yet</p>
                        </div>
                    </#if>
                </div>
            </div>

            <div style="display: flex; gap: 16px; justify-content: center; margin-top: 32px;">
                <a href="/deposit/new" class="btn btn-primary">💰 New Deposit</a>
                <a href="/dashboard" class="btn btn-outline">← Back to Dashboard</a>
            </div>
        </div>
    </div>
</@layout>