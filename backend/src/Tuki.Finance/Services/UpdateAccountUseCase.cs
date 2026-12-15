using Tuki.Finance.Domain;

namespace Tuki.Finance.Application;

/// <summary>Cambiar el nombre y el tipo de una cuenta (TK-70). El saldo inicial no se toca.</summary>
public sealed class UpdateAccountUseCase(IAccountRepository accounts)
{
    public async Task<UpdateAccountResult> ExecuteAsync(
        Guid id, string name, AccountKind kind, CancellationToken cancellationToken)
    {
        var account = await accounts.FindAsync(id, cancellationToken);
        if (account is null)
        {
            return new UpdateAccountResult(UpdateAccountStatus.NotFound);
        }

        account.Name = name;
        account.Kind = kind;

        return await accounts.TryUpdateAsync(account, cancellationToken)
            ? new UpdateAccountResult(UpdateAccountStatus.Updated, AccountDetails.From(account))
            : new UpdateAccountResult(UpdateAccountStatus.DuplicateName);
    }
}

public enum UpdateAccountStatus
{
    Updated,

    /// <summary>No existe o es de otro tenant.</summary>
    NotFound,

    /// <summary>Otra cuenta activa ya usa ese nombre.</summary>
    DuplicateName,
}

/// <param name="Status">Cómo terminó.</param>
/// <param name="Account">La cuenta con los datos nuevos, solo si se actualizó.</param>
public sealed record UpdateAccountResult(UpdateAccountStatus Status, AccountDetails? Account = null);
