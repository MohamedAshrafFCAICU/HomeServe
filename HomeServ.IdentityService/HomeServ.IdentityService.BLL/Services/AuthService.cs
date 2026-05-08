using System.IdentityModel.Tokens.Jwt;
using System.Net.Http.Headers;
using System.Net.Http.Json;
using System.Security.Claims;
using System.Security.Cryptography;
using System.Text;
using HomeServ.IdentityService.BLL.DTOs;
using HomeServ.IdentityService.BLL.Interfaces;
using HomeServ.IdentityService.BLL.Settings;
using HomeServ.IdentityService.DAL.Entities;
using Microsoft.AspNetCore.Identity;
using Microsoft.EntityFrameworkCore;
using Microsoft.Extensions.Configuration;
using Microsoft.Extensions.Options;
using Microsoft.IdentityModel.Tokens;

namespace HomeServ.IdentityService.BLL.Services
{
    public class AuthService : IAuthService
    {
        private readonly UserManager<ApplicationUser> _userManager;
        private readonly JwtSettings _jwtSettings;
        private readonly IHttpClientFactory _httpClientFactory;
        private readonly IConfiguration _configuration;

        public AuthService(UserManager<ApplicationUser> userManager, IOptions<JwtSettings> jwtSettings, IHttpClientFactory httpClientFactory, IConfiguration configuration)
        {
            _userManager = userManager;
            _jwtSettings = jwtSettings.Value;
            _httpClientFactory = httpClientFactory;
            this._configuration = configuration;
        }

        #region Register

        public async Task<AuthResponseDto> RegisterAsync(RegisterDto model)
        {
            var response = new AuthResponseDto();

            if (await _userManager.FindByEmailAsync(model.Email) is not null)
            {
                response.Message = "Email is already registered.";
                return response;
            }

            if (await _userManager.FindByNameAsync(model.UserName) is not null)
            {
                response.Message = "Username is already taken.";
                return response;
            }

            if (!Enum.TryParse<UserType>(model.Type, ignoreCase: true, out var userType)
                || userType == UserType.Admin)
            {
                response.Message = "Invalid user type. Allowed values: Customer, ServiceProvider.";
                return response;
            }

            if (userType == UserType.ServiceProvider && string.IsNullOrWhiteSpace(model.ProfessionType))
            {
                response.Message = "ProfessionType is required for ServiceProvider registration.";
                return response;
            }

            var user = new ApplicationUser
            {
                UserName = model.UserName,
                Email = model.Email,
                DisplayName = model.DisplayName,
                Type = userType,
                ProfessionType = userType == UserType.ServiceProvider ? model.ProfessionType : null
            };

            var result = await _userManager.CreateAsync(user, model.Password);

            if (!result.Succeeded)
            {
                var errors = string.Join(", ", result.Errors.Select(e => e.Description));
                response.Message = $"Registration failed: {errors}";
                return response;
            }

            var roleName = userType.ToString();
            await _userManager.AddToRoleAsync(user, roleName);

            var jwtToken = await GenerateJwtTokenAsync(user);
            var refreshToken = GenerateRefreshToken();

            var tokenString = new JwtSecurityTokenHandler().WriteToken(jwtToken);

            var client = _httpClientFactory.CreateClient("WalletService");

            client.DefaultRequestHeaders.Authorization =
                new AuthenticationHeaderValue("Bearer", tokenString);

            var walletRequest = new CreateWalletRequestDto
            {
                UserId = user.Id,
                InitialBalance = model.InitialBalance ?? 0
            };

            var endpoint = _configuration["Services:WalletService:CreateWalletEndpoint"];

            var walletResponse = await client.PostAsJsonAsync(endpoint, walletRequest);

            if (!walletResponse.IsSuccessStatusCode)
            {
                var walletError = await walletResponse.Content.ReadAsStringAsync();

                await _userManager.DeleteAsync(user);

                response.Message = $"Wallet creation failed: {walletError}";
                return response;
            }

            user.RefreshTokens.Add(refreshToken);
            await _userManager.UpdateAsync(user);

            response.IsAuthenticated = true;
            response.UserId = user.Id;
            response.Email = user.Email;
            response.UserName = user.UserName;
            response.DisplayName = user.DisplayName;
            response.UserType = user.Type.ToString();
            response.ProfessionType = user.ProfessionType;
            response.Roles = new List<string> { roleName };
            response.Token = new JwtSecurityTokenHandler().WriteToken(jwtToken);
            response.TokenExpiresOn = jwtToken.ValidTo;
            response.RefreshToken = refreshToken.Token;
            response.RefreshTokenExpiration = refreshToken.ExpiresOn;
            response.Message = "Registration successful.";

            return response;
        }

        #endregion

        #region Login

        public async Task<AuthResponseDto> LoginAsync(LoginDto model)
        {
            var response = new AuthResponseDto();

            var user = await _userManager.FindByEmailAsync(model.Email);

            if (user is null || !await _userManager.CheckPasswordAsync(user, model.Password))
            {
                response.Message = "Invalid email or password.";
                return response;
            }

            var jwtToken = await GenerateJwtTokenAsync(user);
            var roles = await _userManager.GetRolesAsync(user);

            response.IsAuthenticated = true;
            response.UserId = user.Id;
            response.Email = user.Email;
            response.UserName = user.UserName;
            response.DisplayName = user.DisplayName;
            response.UserType = user.Type.ToString();
            response.ProfessionType = user.ProfessionType;
            response.Roles = roles.ToList();
            response.Token = new JwtSecurityTokenHandler().WriteToken(jwtToken);
            response.TokenExpiresOn = jwtToken.ValidTo;

            if (user.RefreshTokens.Any(t => t.IsActive))
            {
                var activeRefreshToken = user.RefreshTokens.First(t => t.IsActive);
                response.RefreshToken = activeRefreshToken.Token;
                response.RefreshTokenExpiration = activeRefreshToken.ExpiresOn;
            }
            else
            {
                var refreshToken = GenerateRefreshToken();
                user.RefreshTokens.Add(refreshToken);
                await _userManager.UpdateAsync(user);

                response.RefreshToken = refreshToken.Token;
                response.RefreshTokenExpiration = refreshToken.ExpiresOn;
            }

            response.Message = "Login successful.";
            return response;
        }

        #endregion

        #region Refresh Token

        public async Task<AuthResponseDto> RefreshTokenAsync(string token)
        {
            var response = new AuthResponseDto();

            var user = await _userManager.Users
                .Include(u => u.RefreshTokens)
                .SingleOrDefaultAsync(u => u.RefreshTokens.Any(t => t.Token == token));

            if (user is null)
            {
                response.Message = "Invalid refresh token.";
                return response;
            }

            var refreshToken = user.RefreshTokens.Single(t => t.Token == token);

            if (!refreshToken.IsActive)
            {
                response.Message = "Refresh token has expired or been revoked.";
                return response;
            }

            refreshToken.RevokedOn = DateTime.UtcNow;
            var newRefreshToken = GenerateRefreshToken();
            user.RefreshTokens.Add(newRefreshToken);
            await _userManager.UpdateAsync(user);

            var jwtToken = await GenerateJwtTokenAsync(user);
            var roles = await _userManager.GetRolesAsync(user);

            response.IsAuthenticated = true;
            response.UserId = user.Id;
            response.Email = user.Email;
            response.UserName = user.UserName;
            response.DisplayName = user.DisplayName;
            response.UserType = user.Type.ToString();
            response.ProfessionType = user.ProfessionType;
            response.Roles = roles.ToList();
            response.Token = new JwtSecurityTokenHandler().WriteToken(jwtToken);
            response.TokenExpiresOn = jwtToken.ValidTo;
            response.RefreshToken = newRefreshToken.Token;
            response.RefreshTokenExpiration = newRefreshToken.ExpiresOn;
            response.Message = "Token refreshed successfully.";

            return response;
        }

        #endregion

        #region Revoke Token (Logout)

        public async Task<bool> RevokeTokenAsync(string token)
        {
            var user = await _userManager.Users
                .Include(u => u.RefreshTokens)
                .SingleOrDefaultAsync(u => u.RefreshTokens.Any(t => t.Token == token));

            if (user is null)
                return false;

            var refreshToken = user.RefreshTokens.Single(t => t.Token == token);

            if (!refreshToken.IsActive)
                return false;

            refreshToken.RevokedOn = DateTime.UtcNow;
            await _userManager.UpdateAsync(user);

            return true;
        }

        #endregion

        #region Private Helpers

        private async Task<JwtSecurityToken> GenerateJwtTokenAsync(ApplicationUser user)
        {
            var roles = await _userManager.GetRolesAsync(user);

            var claims = new List<Claim>
            {
                new Claim(JwtRegisteredClaimNames.Sub, user.Id),
                new Claim(JwtRegisteredClaimNames.Email, user.Email!),
                new Claim(JwtRegisteredClaimNames.Jti, Guid.NewGuid().ToString()),
                new Claim("uid", user.Id),
                new Claim("displayName", user.DisplayName),
                new Claim("userType", user.Type.ToString())
            };

            if (!string.IsNullOrEmpty(user.ProfessionType))
                claims.Add(new Claim("professionType", user.ProfessionType));

            foreach (var role in roles)
                claims.Add(new Claim(ClaimTypes.Role, role));

            var key = new SymmetricSecurityKey(Encoding.UTF8.GetBytes(_jwtSettings.SecretKey));
            var creds = new SigningCredentials(key, SecurityAlgorithms.HmacSha256);

            var token = new JwtSecurityToken(
                issuer: _jwtSettings.Issuer,
                audience: _jwtSettings.Audience,
                claims: claims,
                expires: DateTime.UtcNow.AddMinutes(_jwtSettings.AccessTokenExpirationInMinutes),
                signingCredentials: creds
            );

            return token;
        }

        private RefreshToken GenerateRefreshToken()
        {
            var randomBytes = new byte[64];
            using var rng = RandomNumberGenerator.Create();
            rng.GetBytes(randomBytes);

            return new RefreshToken
            {
                Token = Convert.ToBase64String(randomBytes),
                ExpiresOn = DateTime.UtcNow.AddDays(_jwtSettings.RefreshTokenExpirationInDays),
                CreatedOn = DateTime.UtcNow
            };
        }

        #endregion
    }
}
