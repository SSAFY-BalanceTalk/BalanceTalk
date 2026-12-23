export default {
    content: ['./index.html', './src/**/*.{vue,js}'],
    theme: {
        extend: {
            fontFamily: {
                sans: ['Inter', 'Noto Sans KR', 'sans-serif'],
            },
            colors: {
                beige: {
                    50: '#FAF8F5',
                    100: '#F4EFE6',
                    200: '#E8DFD1',
                    300: '#D5C7B2',
                    400: '#BBA98F',
                    500: '#9A8670',
                    600: '#7A6852',
                    700: '#5C4D3C',
                    800: '#423629',
                    900: '#2C231A',
                },
                olive: {
                    50: '#F4F5EC',
                    100: '#E6E8D2',
                    500: '#80864F',
                    600: '#6B7042',
                    700: '#555933',
                    800: '#41442A',
                },
                forest: {
                    700: '#2A4A43',
                    800: '#1E3A34',
                    900: '#152925',
                },
                // 나: 네이비
                tide: {
                    50: '#EFF4F7',
                    100: '#DDE8EF',
                    200: '#BBD0DE',
                    500: '#5A82A0',
                    600: '#43698A',
                    700: '#34536E',
                    800: '#273F54',
                },
                // 마감 임박 경고
                alert: {
                    600: '#B4402F',
                    700: '#A23828',
                },
                // 테라코타: 진행 중 표시, 오류 문구
                clay: {
                    50: '#F9F0EC',
                    100: '#F2DFD6',
                    200: '#E4BFAE',
                    500: '#B76F53',
                    600: '#9D5741',
                    700: '#7E4534',
                    800: '#5E3327',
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
