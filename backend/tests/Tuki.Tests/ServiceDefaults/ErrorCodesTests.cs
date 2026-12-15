using Tuki.ServiceDefaults;

namespace Tuki.Tests.ServiceDefaults;

public sealed class ErrorCodesTests
{
    [Theory]
    [InlineData(400, "validation_error")]
    [InlineData(401, "unauthorized")]
    [InlineData(404, "not_found")]
    [InlineData(405, "request_error")]
    [InlineData(500, "internal_error")]
    [InlineData(502, "service_unavailable")]
    [InlineData(503, "service_unavailable")]
    [InlineData(504, "service_unavailable")]
    public void Maps_each_status_to_a_stable_code(int status, string code)
    {
        Assert.Equal(code, ErrorCodes.FromStatus(status));
    }
}
