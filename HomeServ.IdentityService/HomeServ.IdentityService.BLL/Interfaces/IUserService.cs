using HomeServ.IdentityService.BLL.DTOs;

namespace HomeServ.IdentityService.BLL.Interfaces
{
    public interface IUserService
    {
        Task<IEnumerable<UserDto>> GetAllUsersAsync();
        Task<UserDto?> GetUserByIdAsync(string userId);
        Task<IEnumerable<string>> GetAllAdminIdsAsync();
    }
}
