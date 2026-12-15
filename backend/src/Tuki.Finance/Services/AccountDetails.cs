using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Una cuenta con su saldo actual.</summary>
public sealed record AccountDetails(
    Guid Id,
    string Name,
    AccountKind Kind,
    long InitialBalanceCents,
    long BalanceCents,
    bool IncludeInTotal,
    bool Archived,
    DateTimeOffset CreatedAt)
{
    /// <summary>Sin movimientos todavía, el saldo actual es el inicial. Cambia con TK-79.</summary>
    public static AccountDetails From(Account account) => new(
        account.Id,
        account.Name,
        account.Kind,
        account.InitialBalanceCents,
        BalanceCents: account.InitialBalanceCents,
        account.IncludeInTotal,
        Archived: account.ArchivedAt is not null,
        account.CreatedAt);
}
