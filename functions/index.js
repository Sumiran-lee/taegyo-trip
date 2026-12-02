const { onCall, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");

admin.initializeApp();

exports.kakaoAuth = onCall(async (request) => {
  const kakaoAccessToken = request.data?.kakaoAccessToken;

  if (!kakaoAccessToken || typeof kakaoAccessToken !== "string") {
    throw new HttpsError("invalid-argument", "카카오 액세스 토큰이 필요해요");
  }

  let kakaoUser;
  try {
    const response = await fetch("https://kapi.kakao.com/v2/user/me", {
      method: "GET",
      headers: { Authorization: `Bearer ${kakaoAccessToken}` }
    });

    if (!response.ok) {
      throw new Error(`kakao responded with ${response.status}`);
    }
    kakaoUser = await response.json();
  } catch (error) {
    console.error("카카오 토큰 검증 실패:", error);
    throw new HttpsError("unauthenticated", "카카오 토큰이 유효하지 않아요");
  }

  const kakaoId = kakaoUser?.id;
  if (!kakaoId) {
    throw new HttpsError("internal", "카카오 사용자 정보를 가져오지 못했어요");
  }

  const uid = `kakao:${kakaoId}`;
  const kakaoAccount = kakaoUser.kakao_account ?? {};
  const nickname = kakaoAccount.profile?.nickname ?? null;
  const email = kakaoAccount.email ?? null;

  await admin.firestore().collection("users").doc(uid).set(
    {
      provider: "kakao",
      kakaoId,
      nickname,
      email
    },
    { merge: true }
  );

  const customToken = await admin.auth().createCustomToken(uid);
  return { customToken };
});
