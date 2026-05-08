using System;
using System.Collections.Generic;
using System.Linq;
using System.Text;
using System.Threading.Tasks;

namespace HomeServ.IdentityService.BLL.DTOs
{
    public class CreateWalletRequestDto
    {
        public string UserId { get; set; } = string.Empty;
        public decimal InitialBalance { get; set; }
    }
}
