<#include "layout.ftl">
<@layout title="Access Denied">
    <div style="padding: 80px 0; text-align: center;">
        <div class="container">
            <div class="card" style="max-width: 500px; margin: 0 auto; padding: 60px 40px;">
                <div style="font-size: 72px; margin-bottom: 20px;">🔒</div>
                <h1 style="color: var(--white); margin-bottom: 12px;">403</h1>
                <h3 style="color: var(--danger); margin-bottom: 16px;">Access Denied</h3>
                <p style="color: var(--text-secondary); margin-bottom: 24px;">
                    <#if message??>${message}<#else>You don't have permission to access this page.</#if>
                </p>
                <a href="/" class="btn btn-primary">Go Home</a>
            </div>
        </div>
    </div>
</@layout>