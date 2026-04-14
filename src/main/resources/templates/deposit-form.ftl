<#include "layout.ftl">
<@layout title="Deposit Funds">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <h1 style="color: var(--white); margin-bottom: 8px;">Deposit Funds</h1>
                <p style="color: var(--text-secondary);">Add funds to your wallet</p>
            </div>

            <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 32px;">
                <!-- Deposit Form -->
                <div class="card">
                    <h2 style="color: var(--white); margin-bottom: 24px;">Create Deposit Request</h2>

                    <#if error??>
                        <div class="alert alert-error">
                            <span>⚠️</span>
                            <span>${error}</span>
                        </div>
                    </#if>

                    <form action="/deposit/new" method="post">
                        <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                        <div class="form-group">
                            <label for="currencyCode">Select Currency</label>
                            <select id="currencyCode" name="currencyCode" class="form-control" required>
                                <option value="">Choose a currency</option>
                                <#list currencies as currency>
                                    <option value="${currency.code}"
                                            <#if depositRequest.currencyCode?? && depositRequest.currencyCode == currency.code>selected</#if>>
                                        ${currency.code} - ${currency.name}
                                    </option>
                                </#list>
                            </select>
                        </div>

                        <div class="form-group">
                            <label for="amount">Amount</label>
                            <input type="number"
                                   id="amount"
                                   name="amount"
                                   class="form-control"
                                   step="0.000001"
                                   min="0.000001"
                                   placeholder="0.00"
                                   required>
                        </div>

                        <button type="submit" class="btn btn-primary" style="width: 100%;">Create Deposit Request →</button>
                    </form>
                </div>

                <!-- Recent/Pending Deposits Sidebar -->
                <div class="card">
                    <h3 style="color: var(--warning); margin-bottom: 20px;">⏳ Pending Deposits</h3>
                    <#if pendingDeposits?? && pendingDeposits?has_content>
                        <div style="display: flex; flex-direction: column; gap: 16px;">
                            <#list pendingDeposits as deposit>
                                <div style="padding: 16px; background: var(--background); border-radius: var(--border-radius-sm);">
                                    <div style="font-weight: 600; color: var(--white); margin-bottom: 8px;">
                                        ${deposit.amount} ${deposit.currency.code}
                                    </div>
                                    <div style="margin-bottom: 8px;">
                                        <span class="badge badge-warning">PENDING</span>
                                    </div>
                                    <div style="font-size: 14px; color: var(--text-secondary); margin-bottom: 8px;">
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
                            <div style="font-size: 48px; margin-bottom: 16px;">💳</div>
                            <p style="color: var(--text-secondary);">No pending deposits</p>
                        </div>
                    </#if>

                    <div style="margin-top: 24px; text-align: center;">
                        <a href="/deposit/history" class="btn btn-outline" style="width: 100%;">View All Deposits →</a>
                    </div>
                </div>
            </div>
        </div>
    </div>
</@layout>