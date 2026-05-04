using Microsoft.AspNetCore.Identity;

namespace HomeServ.IdentityService.DAL.Entities
{
    public class ApplicationUser : IdentityUser
    {
        public string DisplayName { get; set; } = string.Empty;

        public UserType Type { get; set; }

        public string? ProfessionType { get; set; }

        public ICollection<RefreshToken> RefreshTokens { get; set; } = new List<RefreshToken>();
    }
}
