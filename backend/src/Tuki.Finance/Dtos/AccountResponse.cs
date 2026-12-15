using Tuki.Finance.Application;
using Tuki.Finance.Domain;

namespace Tuki.Finance.Api;

/// <summary>Esquema Account del contrato.</summary>
public sealed record AccountResponse(
    Guid Id,
    string Name,
    string Kind,
    long InitialBalanceCents,
    long BalanceCents,
    bool IncludeInTotal,
    bool Archived,
    DateTimeOffset CreatedAt
)
{
    public static AccountResponse From(AccountDetails account) =>
        new(
            account.Id,
            account.Name,
            account.Kind.ToCode(),
            account.InitialBalanceCents,
            account.BalanceCents,
            account.IncludeInTotal,
            account.Archived,
            account.CreatedAt
        );
}

/// <summary>Respuesta de GET /accounts.</summary>
public sealed record AccountListResponse(IReadOnlyList<AccountResponse> Items);
