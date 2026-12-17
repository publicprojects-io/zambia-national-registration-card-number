# ==== zambia-national-registration-card-number
defp validate_compact(s) do
  # A National Registration Card number is nine digits once the slashes are removed.
  with :ok <- check_digits(s, [9]) do
    # The last digit is the citizenship category, 1 to 3; anything else is Structure.
    if :binary.at(s, 8) in ?1..?3, do: :ok, else: {:error, :structure}
  end
end
# TESTS
test "covers worked cases" do
  expect("12345678", :length)
  expect("123456/78/4", :structure)
  expect("479974/11/3", :ok)
end
