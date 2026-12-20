using Microsoft.EntityFrameworkCore;
using Npgsql;

namespace Tuki.Finance.Infrastructure;

public static class UniqueNameExtensions
{
    /// <summary>
    /// Guarda los cambios de una entidad cuyo nombre no se repite. Lo decide el índice único y
    /// no una consulta previa: así tampoco se repite cuando dos peticiones llegan a la vez.
    /// </summary>
    /// <returns>Falso si el nombre ya existe; en ese caso no guarda nada.</returns>
    public static async Task<bool> TrySaveUniqueNameAsync(
        this FinanceContext db,
        object entity,
        string uniqueIndex,
        CancellationToken cancellationToken
    )
    {
        try
        {
            await db.SaveChangesAsync(cancellationToken);
            return true;
        }
        catch (DbUpdateException error)
            when (error.InnerException is PostgresException { SqlState: PostgresErrorCodes.UniqueViolation } violation
                && violation.ConstraintName == uniqueIndex
            )
        {
            db.Entry(entity).State = EntityState.Detached;
            return false;
        }
    }
}
