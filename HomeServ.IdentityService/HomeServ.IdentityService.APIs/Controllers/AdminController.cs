using HomeServ.IdentityService.BLL.Interfaces;
using Microsoft.AspNetCore.Authorization;
using Microsoft.AspNetCore.Mvc;

namespace HomeServ.IdentityService.APIs.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    [Authorize(Roles = "Admin")]
    public class AdminController : ControllerBase
    {
        private readonly IUserService _userService;

        public AdminController(IUserService userService)
        {
            _userService = userService;
        }

        [HttpGet("users")]
        public async Task<IActionResult> GetAllUsers()
        {
            var users = await _userService.GetAllUsersAsync();
            return Ok(users);
        }

        [HttpGet("users/{id}")]
        public async Task<IActionResult> GetUserById(string id)
        {
            var user = await _userService.GetUserByIdAsync(id);

            if (user is null)
                return NotFound(new { Message = $"User with ID '{id}' not found." });

            return Ok(user);
        }

    
        [AllowAnonymous]
        [HttpGet("admin-ids")]
        public async Task<IActionResult> GetAllAdminIds()
        {
            var adminIds = await _userService.GetAllAdminIdsAsync();
            return Ok(adminIds);
        }
    }
}
