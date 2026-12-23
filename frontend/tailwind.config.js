export default {
    content: ['./index.html', './src/**/*.{vue,js}'],
    theme: {
        extend: {
            fontFamily: {
                sans: ['Gowun Dodum', 'Noto Sans KR', 'sans-serif'],
                hand: ['Gaegu', 'Gowun Dodum', 'sans-serif'], // 제목 손글씨
                crayon: ['Jua', 'sans-serif'], // 로비 큰 제목
                logo: ['Caveat', 'cursive'], // 로고, VS
            },
            // 이름은 예전 그대로 두고 값만 모눈 공책 색으로 바꿨습니다. (beige: 종이와 파란 연필, olive: 초록 크레용, forest: 파랑)
            colors: {
                beige: {
                    50: '#FFFBEF',
                    100: '#F7F2E4',
                    200: '#DBE3E0',
                    300: '#A9C0D0',
                    400: '#7F9FBD',
                    500: '#56748F',
                    600: '#48657D',
                    700: '#3C566A',
                    800: '#2864A4',
                    900: '#27404F',
                },
                olive: {
                    50: '#E9F1DC',
                    100: '#CFE2BD',
                    500: '#FFCC00',
                    600: '#1F7D43',
                    700: '#1A6A39',
                    800: '#14502B',
                },
                forest: {
                    700: '#2F70B4',
                    800: '#2864A4',
                    900: '#1C4A7D',
                },
                // 나: 네이비
                tide: {
                    50: '#EAF1F8',
                    100: '#DBE7F5',
                    200: '#A9C6E6',
                    500: '#4A7BB0',
                    600: '#2F5F98',
                    700: '#24497A',
                    800: '#1B3A68',
                },
                // 마감 임박 경고
                alert: {
                    600: '#CF3B22',
                    700: '#B8301A',
                },
                // 빨강 크레용: 진행 중 표시, 오류 문구
                clay: {
                    50: '#FDEAE2',
                    100: '#FAD5C8',
                    200: '#F3AE97',
                    500: '#EE4B2B',
                    600: '#CF3B22',
                    700: '#AD3019',
                    800: '#84240F',
                },
            },
            borderRadius: {
                xs: '4px',
            },
            backdropBlur: {
                xs: '2px',
            },
            boxShadow: {
                xs: '0 1px 2px rgba(44, 35, 26, 0.06)',
                card: '0 1px 2px rgba(44, 35, 26, 0.05), 0 6px 18px -8px rgba(44, 35, 26, 0.14)',
                lift: '0 2px 4px rgba(44, 35, 26, 0.06), 0 16px 32px -12px rgba(44, 35, 26, 0.22)',
            },
            keyframes: {
                'fade-up': {
                    '0%': { opacity: '0', transform: 'translateY(6px)' },
                    '100%': { opacity: '1', transform: 'translateY(0)' },
                },
            },
            animation: {
                'fade-up': 'fade-up 0.25s ease-out both',
            },
        },
    },
}
