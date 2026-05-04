using System.ComponentModel.DataAnnotations;

namespace HomeServ.IdentityService.BLL.DTOs
{
    public class RegisterDto
    {
        [Required]
        [StringLength(50, MinimumLength = 3)]
        public string UserName { get; set; } = string.Empty;

        [Required]
        [EmailAddress]
        public string Email { get; set; } = string.Empty;

        [Required]
        [StringLength(100, MinimumLength = 6)]
        public string Password { get; set; } = string.Empty;

        [Required]
        [StringLength(100)]
        public string DisplayName { get; set; } = string.Empty;

        [Required]
        public string Type { get; set; } = string.Empty;
        public string? ProfessionType { get; set; }
        public decimal? InitialBalance { get; set; }
    }
}
