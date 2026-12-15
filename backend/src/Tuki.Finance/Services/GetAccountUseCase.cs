namespace Tuki.Finance.Application;

/// <summary>Ver una cuenta, activa o archivada, para abrir su formulario (TK-70).</summary>
public sealed class GetAccountUseCase(IAccountRepository accounts, IMovementRepository movements)
{
    /// <returns>La cuenta, o nulo si no existe o es de otro tenant.</returns>
    public async Task<AccountDetails?> ExecuteAsync(Guid id, CancellationToken cancellationToken)
    {
        var account = await accounts.FindAsync(id, cancellationToken);
        return account is null
            ? null
            : AccountDetails.From(account, await movements.GetNetCentsAsync(id, cancellationToken));
    }
}
