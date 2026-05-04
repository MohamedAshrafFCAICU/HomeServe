using System.Text.Json.Serialization;

namespace HomeServ.IdentityService.BLL.DTOs
{
    public class AuthResponseDto
    {
        public string Message { get; set; } = string.Empty;
        public bool IsAuthenticated { get; set; }
        public string? UserId { get; set; }
        public string? Email { get; set; }
        public string? UserName { get; set; }
        public string? DisplayName { get; set; }
        public string? UserType { get; set; }
        public string? ProfessionType { get; set; }
        public List<string> Roles { get; set; } = new();
        public string? Token { get; set; }
        public DateTime? TokenExpiresOn { get; set; }

        [JsonIgnore]
        public string? RefreshToken { get; set; }

        public DateTime? RefreshTokenExpiration { get; set; }
    }
}
