import { describe, expect, it } from "vitest";
import {
  encodeForm,
  getCaptchaUrl,
  loginWithPassword,
} from "./auth";

describe("encodeForm", () => {
  it("encodes special characters as URL form data", () => {
    expect(
      encodeForm({
        userName: "admin",
        password: "a&b",
        verifyCode: "12 34",
      }).toString(),
    ).toBe("userName=admin&password=a%26b&verifyCode=12+34");
  });
});

describe("loginWithPassword", () => {
  it("returns a URL-encoded login request body", () => {
    const request = loginWithPassword({
      userName: "admin",
      password: "123456",
      verifyCode: "abcd",
    });

    expect(request.headers["Content-Type"]).toContain(
      "application/x-www-form-urlencoded",
    );
    expect(request.data.toString()).toContain("userName=admin");
  });
});

describe("getCaptchaUrl", () => {
  it("uses the backend captcha path without the admin API prefix", () => {
    expect(getCaptchaUrl()).toMatch(
      /^\/common\/kaptcha\?t=\d+$/,
    );
  });
});
