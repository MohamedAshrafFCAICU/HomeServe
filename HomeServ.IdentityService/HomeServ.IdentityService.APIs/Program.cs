using HomeServ.IdentityService.BLL.Extensions;
using HomeServ.IdentityService.DAL.Extensions;
using Microsoft.OpenApi.Models;

namespace HomeServ.IdentityService.APIs
{
    public class Program
    {
        public static async Task Main(string[] args)
        {
            var builder = WebApplication.CreateBuilder(args);

            #region Configure Services

            builder.Services.AddControllers();

            builder.Services.AddIdentityServices(builder.Configuration);

            builder.Services.AddHttpClient("WalletService", client =>
            {
                client.BaseAddress = new Uri(
                    builder.Configuration["Services:WalletService:BaseUrl"]!
                );
            });

            builder.Services.AddEndpointsApiExplorer();
            builder.Services.AddSwaggerGen(options =>
            {
                options.SwaggerDoc("v1", new OpenApiInfo
                {
                    Title = "HomeServ Identity Service API",
                    Version = "v1",
                    Description = "Identity microservice for the HomeServ On-Demand Home Services Marketplace. Handles user registration, authentication (JWT + Refresh Tokens), and user management."
                });

                options.AddSecurityDefinition("Bearer", new OpenApiSecurityScheme
                {
                    Name = "Authorization",
                    Type = SecuritySchemeType.Http,
                    Scheme = "Bearer",
                    BearerFormat = "JWT",
                    In = ParameterLocation.Header,
                    Description = "Enter your JWT token. Example: eyJhbGciOiJIUzI1NiIs..."
                });

                options.AddSecurityRequirement(new OpenApiSecurityRequirement
                {
                    {
                        new OpenApiSecurityScheme
                        {
                            Reference = new OpenApiReference
                            {
                                Type = ReferenceType.SecurityScheme,
                                Id = "Bearer"
                            }
                        },
                        Array.Empty<string>()
                    }
                });
            });

            builder.Services.AddCors(options =>
            {
                options.AddPolicy("AllowAll", policy =>
                {
                    policy.AllowAnyOrigin()
                          .AllowAnyMethod()
                          .AllowAnyHeader();
                });
            });

            #endregion

            var app = builder.Build();

            #region Apply Migrations & Seed Data

            await app.Services.ApplyPendingMigrationsAsync();
            await app.Services.SeedAdminUsersAsync();

            #endregion

            #region Configure Middleware Pipeline

            if (app.Environment.IsDevelopment())
            {
                app.UseSwagger();
                app.UseSwaggerUI();
            }

            // app.UseHttpsRedirection(); // Disabled: not needed for local dev and breaks Gateway HTTP routing

            app.UseCors("AllowAll");

            app.UseAuthentication();
            app.UseAuthorization();

            app.MapControllers();

            #endregion

            app.Run();
        }
    }
}
