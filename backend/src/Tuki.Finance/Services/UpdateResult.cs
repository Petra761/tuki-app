namespace Tuki.Finance.Application;

public enum UpdateStatus
{
    Updated,

    /// <summary>No existe o es de otro tenant.</summary>
    NotFound,

    /// <summary>Otro dato del tenant ya usa ese nombre.</summary>
    DuplicateName,
}

/// <param name="Status">Cómo terminó.</param>
/// <param name="Value">Los datos nuevos, solo si se actualizó.</param>
public sealed record UpdateResult<T>(UpdateStatus Status, T? Value = null)
    where T : class;
