<#include "layout.ftl">
<@layout title="<#if isEdit>Edit<#else>Add</#if> Currency">
    <div style="padding: 40px 0;">
        <div class="container">
            <div class="card fade-in" style="max-width: 600px; margin: 0 auto;">
                <div style="margin-bottom: 24px;">
                    <h1 style="color: var(--white); margin-bottom: 8px;">
                        <#if isEdit>Edit ${currency.code?html}<#else>Add Currency</#if>
                    </h1>
                    <p style="color: var(--text-secondary);">
                        <#if isEdit>Update currency details<#else>Add a new currency to the system</#if>
                    </p>
                </div>

                <#if error??>
                    <div class="alert alert-error" style="margin-bottom: 24px;">
                        <span>⚠️</span>
                        <span>${error?html}</span>
                    </div>
                </#if>

                <form action="<#if isEdit>/admin/currencies/${currency.id}<#else>/admin/currencies</#if>" method="post" enctype="multipart/form-data">
                    <input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}"/>

                    <div class="form-group">
                        <label for="code">Currency Code</label>
                        <input type="text"
                               id="code"
                               name="code"
                               class="form-control"
                               value="${currency.code!''}"
                               required
                               minlength="2"
                               maxlength="10"
                               placeholder="BTC, ETH, USD...">
                    </div>

                    <div class="form-group">
                        <label for="name">Name</label>
                        <input type="text"
                               id="name"
                               name="name"
                               class="form-control"
                               value="${currency.name!''}"
                               required
                               placeholder="Bitcoin, Ethereum...">
                    </div>

                    <div class="form-group">
                        <label for="type">Type</label>
                        <select id="type" name="type" class="form-control" required>
                            <option value="CRYPTO" <#if currency?? && currency.crypto>selected</#if>>CRYPTO</option>
                            <option value="FIAT" <#if currency?? && currency.fiat>selected</#if>>FIAT</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label for="iconFile">Upload Icon</label>
                        <#if currency?? && currency.iconUrl?? && currency.iconUrl != "">
                            <div style="margin-bottom: 8px;">
                                <img src="${currency.iconUrl}" alt="${currency.code?html}" style="width: 32px; height: 32px; vertical-align: middle;">
                                <span style="color: var(--text-muted); font-size: 12px; margin-left: 8px;">Current icon</span>
                            </div>
                        </#if>
                        <input type="file"
                               id="iconFile"
                               name="iconFile"
                               class="form-control"
                               accept="image/png, image/jpeg, image/svg+xml"
                               style="padding: 8px;">
                        <small style="color: var(--text-secondary); font-size: 12px; margin-top: 4px; display: block;">PNG, JPG or SVG. Leave empty to keep current icon.</small>
                    </div>

                    <div class="form-group">
                        <label for="minAmount">Minimum Amount</label>
                        <input type="number"
                               id="minAmount"
                               name="minAmount"
                               class="form-control"
                               step="0.00000001"
                               min="0"
                               value="${(currency.minAmount)!'0.000001'}"
                               placeholder="0.000001">
                    </div>

                    <div style="display: flex; gap: 16px; margin-top: 32px;">
                        <button type="submit" class="btn btn-primary" style="flex: 1;">
                            <#if isEdit>💾 Save Changes<#else>+ Add Currency</#if>
                        </button>
                        <a href="/admin/currencies" class="btn btn-outline">Cancel</a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</@layout>