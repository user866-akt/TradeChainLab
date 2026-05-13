<#include "layout.ftl">
<@layout title="Page Not Found">
    <div style="padding: 80px 0; text-align: center;">
        <div class="container">
            <div class="card" style="max-width: 500px; margin: 0 auto; padding: 60px 40px;">
                <div style="font-size: 72px; margin-bottom: 20px;">🔍</div>
                <h1 style="color: var(--white); margin-bottom: 12px;">404</h1>
                <h3 style="color: var(--warning); margin-bottom: 16px;">Page Not Found</h3>
                <p style="color: var(--text-secondary); margin-bottom: 8px;">
                    <#if path??>${path}<#else>The page you requested</#if> does not exist.
                </p>
                <p style="color: var(--text-muted); font-size: 14px; margin-bottom: 24px;">Check the URL or return to home page.</p>
                <a href="/" class="btn btn-primary">Go Home</a>
            </div>
        </div>
    </div>
</@layout>