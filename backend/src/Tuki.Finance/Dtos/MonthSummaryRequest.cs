using System.ComponentModel.DataAnnotations;
using System.Globalization;
using Microsoft.AspNetCore.Mvc;

namespace Tuki.Finance.Api;

/// <summary>Filtros de GET /summary/month. El nombre explícito es el que sale en los errores.</summary>
public sealed class MonthSummaryRequest
{
    /// <summary>El año no empieza por 0: antes del año 1 no hay fechas con las que calcular.</summary>
    [FromQuery(Name = "month")]
    [Required(ErrorMessage = "El mes es obligatorio.")]
    [RegularExpression("[1-9][0-9]{3}-(0[1-9]|1[0-2])", ErrorMessage = "El mes va como 2026-12.")]
    public string? Month { get; init; }

    [FromQuery(Name = "accountId")]
    public Guid? AccountId { get; init; }

    /// <summary>Solo después de validar.</summary>
    public DateOnly ToFirstDay() => DateOnly.ParseExact($"{Month}-01", "yyyy-MM-dd", CultureInfo.InvariantCulture);
}
