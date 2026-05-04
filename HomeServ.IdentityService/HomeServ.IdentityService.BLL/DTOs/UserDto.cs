namespace HomeServ.IdentityService.BLL.DTOs
{
    public class UserDto
    {
        public string Id { get; set; } = string.Empty;
        public string Email { get; set; } = string.Empty;
        public string UserName { get; set; } = string.Empty;
        public string DisplayName { get; set; } = string.Empty;
        public string Type { get; set; } = string.Empty;
        public string? ProfessionType { get; set; }
        public List<string> Roles { get; set; } = new();
    }
}
