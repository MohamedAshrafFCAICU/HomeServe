using HomeServ.IdentityService.BLL.DTOs;
using HomeServ.IdentityService.BLL.Interfaces;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace HomeServ.IdentityService.APIs.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class AccountController : ControllerBase
    {
        private readonly IAuthService _authService;

        public AccountController(IAuthService authService)
        {
            _authService = authService;
        }

        [HttpPost("register")]
        public async Task<IActionResult> Register([FromBody] RegisterDto model)
        {
            if (!ModelState.IsValid)
                return BadRequest(ModelState);

            var result = await _authService.RegisterAsync(model);

            if (!result.IsAuthenticated)
                return BadRequest(new { result.Message });

            SetRefreshTokenInCookie(result.RefreshToken!, result.RefreshTokenExpiration!.Value);

            return Ok(result);
        }

        [HttpPost("login")]
        public async Task<IActionResult> Login([FromBody] LoginDto model)
        {
            if (!ModelState.IsValid)
                return BadRequest(ModelState);

            var result = await _authService.LoginAsync(model);

            if (!result.IsAuthenticated)
                return BadRequest(new { result.Message });

            if (!string.IsNullOrEmpty(result.RefreshToken))
                SetRefreshTokenInCookie(result.RefreshToken, result.RefreshTokenExpiration!.Value);

            return Ok(result);
        }

        [HttpPost("refresh-token")]
        public async Task<IActionResult> RefreshToken([FromBody] RefreshTokenRequest? request = null)
        {
            var refreshToken = Request.Cookies["refreshToken"] ?? request?.RefreshToken;

            if (string.IsNullOrEmpty(refreshToken))
                return BadRequest(new { Message = "Refresh token is required." });

            var result = await _authService.RefreshTokenAsync(refreshToken);

            if (!result.IsAuthenticated)
                return BadRequest(new { result.Message });

            SetRefreshTokenInCookie(result.RefreshToken!, result.RefreshTokenExpiration!.Value);

            return Ok(result);
        }

       
        [Authorize]
        [HttpPost("revoke-token")]
        public async Task<IActionResult> RevokeToken([FromBody] RefreshTokenRequest? request = null)
        {
            var refreshToken = Request.Cookies["refreshToken"] ?? request?.RefreshToken;

            if (string.IsNullOrEmpty(refreshToken))
                return BadRequest(new { Message = "Refresh token is required." });

            var isRevoked = await _authService.RevokeTokenAsync(refreshToken);

            if (!isRevoked)
                return BadRequest(new { Message = "Invalid or already revoked token." });

            // Remove the cookie
            Response.Cookies.Delete("refreshToken");

            return Ok(new { Message = "Token revoked successfully." });
        }

        #region Private Helpers

        private void SetRefreshTokenInCookie(string refreshToken, DateTime expires)
        {
            var cookieOptions = new CookieOptions
            {
                HttpOnly = true,
                Secure = true,
                SameSite = SameSiteMode.Strict,
                Expires = expires
            };

            Response.Cookies.Append("refreshToken", refreshToken, cookieOptions);
        }

        #endregion
    }

    public class RefreshTokenRequest
    {
        public string? RefreshToken { get; set; }
    }
}
