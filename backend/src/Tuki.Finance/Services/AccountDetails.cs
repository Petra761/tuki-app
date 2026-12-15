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
    DateTimeOffset CreatedAt
)
{
    /// <param name="account">La cuenta.</param>
    /// <param name="movementsNetCents">Sus ingresos menos sus gastos (TK-79).</param>
    public static AccountDetails From(Account account, long movementsNetCents) =>
        new(
            account.Id,
            account.Name,
            account.Kind,
            account.InitialBalanceCents,
            BalanceCents: account.InitialBalanceCents + movementsNetCents,
            account.IncludeInTotal,
            Archived: account.ArchivedAt is not null,
            account.CreatedAt
        );
}
