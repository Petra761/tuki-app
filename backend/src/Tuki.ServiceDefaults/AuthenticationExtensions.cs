using Microsoft.AspNetCore.Authentication.JwtBearer;
using Microsoft.AspNetCore.Builder;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.DependencyInjection;
using Microsoft.Extensions.Hosting;
using Microsoft.IdentityModel.Tokens;

namespace Tuki.ServiceDefaults;

public static class AuthenticationExtensions
{
    /// <summary>
    /// Valida el JWT de Tuki en cada petición. Cada servicio lo llama: ninguno confía solo en
    /// que el Gateway ya lo validó.
    /// </summary>
    public static WebApplicationBuilder AddTukiJwtAuthentication(this WebApplicationBuilder builder)
    {
        var section = builder.Configuration.GetSection(JwtOptions.SectionName);
        var jwt = section.Get<JwtOptions>() ?? new JwtOptions();
        jwt.Validate(builder.Environment.IsDevelopment());

        builder.Services.Configure<JwtOptions>(section);
        builder.Services
            .AddAuthentication(JwtBearerDefaults.AuthenticationScheme)
            .AddJwtBearer(options =>
            {
                // Conserva los nombres cortos (sub, tenant_id) en vez de los largos de .NET.
                options.MapInboundClaims = false;
                options.TokenValidationParameters = new TokenValidationParameters
                {
                    ValidIssuer = jwt.Issuer,
                    ValidAudience = jwt.Audience,
                    IssuerSigningKey = jwt.CreateSigningKey(),
                    ValidAlgorithms = [SecurityAlgorithms.HmacSha256],
                    NameClaimType = TukiClaims.Name,
                    ClockSkew = TimeSpan.FromMinutes(1),
                };
            });

        return builder;
    }
}
