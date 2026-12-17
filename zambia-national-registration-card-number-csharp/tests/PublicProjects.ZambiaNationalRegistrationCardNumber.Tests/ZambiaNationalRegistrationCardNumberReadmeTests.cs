// The README's code examples, run as tests so that the README cannot drift from the code.
// Generated from the same snippets as the README.
using System.Linq;
using Xunit;

namespace PublicProjects.Tests;

public class ZambiaNationalRegistrationCardNumberReadmeTests
{
    /// <summary>README: 1. Validate what the user typed</summary>
    [Fact]
    public void Tutorial1()
    {
        var typed = "123456/78/1";
        if (ZambiaNationalRegistrationCardNumber.Validate(typed) is null)
        {
            // Accept the value.
        }
        Assert.True(ZambiaNationalRegistrationCardNumber.IsValid(typed));
    }

    /// <summary>README: 2. Tell the user what is wrong</summary>
    [Fact]
    public void Tutorial2()
    {
        static string Message(ZambiaNationalRegistrationCardNumberError error) => error switch
        {
                ZambiaNationalRegistrationCardNumberError.Characters => "This number contains characters that are not allowed.",
                ZambiaNationalRegistrationCardNumberError.Length => "This number has the wrong number of characters.",
                ZambiaNationalRegistrationCardNumberError.Checksum => "This number looks mistyped: its check digit does not match.",
                ZambiaNationalRegistrationCardNumberError.Date => "The date of birth in this number is not a real date.",
                ZambiaNationalRegistrationCardNumberError.Structure => "This number does not follow the issuing rules.",
            _ => "This number is not valid.",
        };

        var error = ZambiaNationalRegistrationCardNumber.Validate("\u00a723456/78/1");
        Assert.Equal("This number contains characters that are not allowed.", error is { } e ? Message(e) : "");
    }

    /// <summary>README: 3. Keep the validated value</summary>
    [Fact]
    public void Tutorial3()
    {
        static string Record(ZambiaNationalRegistrationCardNumber id) => $"stored {id.Value.Length} characters";

        var id = ZambiaNationalRegistrationCardNumber.Parse("123456/78/1");
        Assert.Equal("123456781", id.Value);
        Assert.Equal("stored 9 characters", Record(id));
    }

    /// <summary>README: 4. Normalize before storing</summary>
    [Fact]
    public void Tutorial4()
    {
        Assert.Equal("123456781", ZambiaNationalRegistrationCardNumber.Compact("123456/78/1"));
    }

    /// <summary>README: 5. Check many values at once</summary>
    [Fact]
    public void Tutorial5()
    {
        string[] inputs = ["123456/78/1", "\u00a723456/78/1", ""];
        var accepted = inputs.Where(ZambiaNationalRegistrationCardNumber.IsValid).ToArray();
        Assert.Equal(new[] { "123456/78/1" }, accepted);

        var problems = inputs.Select(ZambiaNationalRegistrationCardNumber.Validate).Where(error => error is not null).ToArray();
        Assert.Equal(2, problems.Length);
    }

    /// <summary>README: 6. Catch an invalid value</summary>
    [Fact]
    public void Tutorial6()
    {
        var thrown = Assert.Throws<ZambiaNationalRegistrationCardNumberException>(() => ZambiaNationalRegistrationCardNumber.Parse("\u00a723456/78/1"));
        Assert.Equal(ZambiaNationalRegistrationCardNumberError.Characters, thrown.Error);
        Assert.False(ZambiaNationalRegistrationCardNumber.TryParse("\u00a723456/78/1", out _));
    }
}
