<#include "layout.ftl">
<@layout title="Server Error">
    <div style="padding: 80px 0; text-align: center;">
        <div class="container">
            <div class="card" style="max-width: 500px; margin: 0 auto; padding: 60px 40px;">
                <div style="font-size: 72px; margin-bottom: 20px;">⚠️</div>
                <h1 style="color: var(--white); margin-bottom: 12px;">500</h1>
                <h3 style="color: var(--danger); margin-bottom: 16px;">Something went wrong</h3>
                <p style="color: var(--text-secondary); margin-bottom: 24px;">
                    <#if message??>${message}<#else>An unexpected error occurred. Please try again later.</#if>
                </p>
                <a href="/" class="btn btn-primary">Go Home</a>
            </div>
        </div>
    </div>
</@layout>