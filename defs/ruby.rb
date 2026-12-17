# ==== zambia-national-registration-card-number
def validate_compact(s)
  # A National Registration Card number is nine digits once the slashes are removed.
  shape = check_digits(s, 9)
  return shape if shape

  # The last digit is the citizenship category, 1 to 3; anything else is Structure.
  %w[1 2 3].include?(s[8]) ? nil : :structure
end
# TESTS
def test_covers_worked_cases
  assert_kind "12345678", :length
  assert_kind "123456/78/4", :structure
  assert_kind "479974/11/3", nil
end
