<#include "layout.ftl">
<@layout title="My Wallets">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="margin-bottom: 32px;">
                <h1 style="color: var(--white); margin-bottom: 8px;">My Wallets</h1>
                <p style="color: var(--text-secondary);">Manage your cryptocurrency and fiat wallets</p>
            </div>

            <div class="card" style="margin-bottom: 32px; background: linear-gradient(135deg, var(--white) 0%, var(--accent) 100%);">
                <h3 style="color: var(--white); margin-bottom: 8px; opacity: 0.9;">Total Balance (estimated)</h3>
                <div style="font-size: 48px; font-weight: 700; color: var(--white);">$${totalBalance} USD</div>
            </div>

            <div class="card">
                <#if wallets?? && wallets?has_content>
                    <div class="table-wrapper">
                        <table class="table">
                            <thead>
                            <tr>
                                <th>Currency</th>
                                <th>Type</th>
                                <th>Balance</th>
                                <th>Reserved</th>
                                <th>Available</th>
                                <th>Actions</th>
                            </tr>
                            </thead>
                            <tbody>
                            <#list wallets as wallet>
                                <tr>
                                    <td>
                                        <div style="display: flex; align-items: center; gap: 12px;">
                                            <#if wallet.iconUrl??>
                                                <img src="${wallet.iconUrl}" alt="${wallet.currencyCode}" style="width: 24px; height: 24px;">
                                            <#else>
                                                <div style="width: 24px; height: 24px; background: var(--accent); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: var(--white); font-size: 12px;">
                                                    ${wallet.currencyCode?substring(0,1)}
                                                </div>
                                            </#if>
                                            <div>
                                                <strong style="color: var(--white);">${wallet.currencyCode}</strong><br>
                                                <small style="color: var(--text-secondary);">${wallet.currencyName}</small>
                                            </div>
                                        </div>
                                    </td>
                                    <td>
                                        <#if wallet.currencyType == "CRYPTO">
                                            <span class="badge badge-info">Crypto</span>
                                        <#else>
                                            <span class="badge badge-success">Fiat</span>
                                        </#if>
                                    </td>
                                    <td style="font-weight: 600;">${wallet.balance}</td>
                                    <td style="color: var(--text-secondary);">${wallet.reservedBalance}</td>
                                    <td><strong style="color: var(--success);">${wallet.availableBalance}</strong></td>
                                    <td>
                                        <a href="/deposit/new?currency=${wallet.currencyCode}" class="btn btn-primary" style="padding: 8px 16px; font-size: 12px;">Deposit</a>
                                    </td>
                                </tr>
                            </#list>
                            </tbody>
                        </table>
                    </div>
                <#else>
                    <div style="text-align: center; padding: 60px 20px;">
                        <div style="font-size: 64px; margin-bottom: 20px;">💳</div>
                        <h3 style="color: var(--white); margin-bottom: 12px;">No wallets found</h3>
                        <p style="color: var(--text-secondary); margin-bottom: 24px;">Please contact support if you think this is an error.</p>
                    </div>
                </#if>
            </div>

            <div style="display: flex; gap: 16px; justify-content: center; margin-top: 32px;">
                <a href="/deposit/new" class="btn btn-primary">💰 New Deposit</a>
                <a href="/deposit/history" class="btn btn-outline">📊 Deposit History</a>
                <a href="/dashboard" class="btn btn-outline">← Back to Dashboard</a>
            </div>
        </div>
    </div>
</@layout>