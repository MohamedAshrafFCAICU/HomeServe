using HomeServ.IdentityService.DAL.Entities;
using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;

namespace HomeServ.IdentityService.DAL.Configurations
{
    public class ApplicationUserConfiguration : IEntityTypeConfiguration<ApplicationUser>
    {
        public void Configure(EntityTypeBuilder<ApplicationUser> builder)
        {
            builder.Property(u => u.DisplayName)
                   .IsRequired()
                   .HasMaxLength(100);

            builder.Property(u => u.ProfessionType)
                   .IsRequired(false)
                   .HasMaxLength(50);

            builder.Property(u => u.Type)
                   .HasConversion<string>()
                   .HasMaxLength(20)
                   .IsRequired();

            builder.OwnsMany(u => u.RefreshTokens, rt =>
            {
                rt.WithOwner().HasForeignKey("UserId");

                rt.Property(r => r.Token)
                  .IsRequired()
                  .HasMaxLength(256);

                rt.Property(r => r.ExpiresOn)
                  .IsRequired();

                rt.Property(r => r.CreatedOn)
                  .IsRequired();

                rt.Property(r => r.RevokedOn)
                  .IsRequired(false);

                rt.HasKey("UserId", "Token");

                rt.ToTable("RefreshTokens");
            });
        }
    }
}
