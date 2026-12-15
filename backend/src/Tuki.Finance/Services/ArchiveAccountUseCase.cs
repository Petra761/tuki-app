namespace Tuki.Finance.Application;

/// <summary>Archivar una cuenta: deja de listarse, sin borrar nada (TK-71).</summary>
public sealed class ArchiveAccountUseCase(IAccountRepository accounts, TimeProvider time)
{
    /// <returns>Falso si no existe o es de otro tenant. Archivar dos veces no es un error.</returns>
    public async Task<bool> ExecuteAsync(Guid id, CancellationToken cancellationToken)
    {
        var account = await accounts.FindAsync(id, cancellationToken);
        if (account is null)
        {
            return false;
        }

        account.Archive(time.GetUtcNow());
        return await accounts.TryUpdateAsync(account, cancellationToken);
    }
}
