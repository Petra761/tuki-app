using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

namespace Tuki.Finance.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class AddIncludeInTotal : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            // Las cuentas que ya existen siguen contando en el saldo total. Con el false que
            // propone EF, el saldo de todas las personas pasaría a cero.
            migrationBuilder.AddColumn<bool>(
                name: "include_in_total",
                schema: "finance",
                table: "accounts",
                type: "boolean",
                nullable: false,
                defaultValue: true);
        }

        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropColumn(
                name: "include_in_total",
                schema: "finance",
                table: "accounts");
        }
    }
}
