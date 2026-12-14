export type Lang = 'en' | 'ar';

export interface Dictionary {
  appTitle: string;
  tagline: string;
  switchLabel: string;
  userSectionTitle: string;
  userLabel: string;
  userPlaceholder: string;
  show: string;
  loading: string;
  invalidId: string;
  sampleUsers: string;
  ratedMovies: (count: number) => string;
  likedMovies: (count: number) => string;
  recommendationsTitle: (userId: number) => string;
  emptyRecommendations: string;
  score: string;
  because: (title: string) => string;
  similarTitle: (title: string) => string;
  similarSubtitle: string;
  close: string;
  viewSimilar: string;
  movieFallback: (movieId: number) => string;
  errorTitle: string;
  tryAgain: string;
  healthLine: (users: number, movies: number, ratings: number) => string;
  apiUnreachable: string;
  hint: string;
}

const format = (value: number): string => value.toLocaleString('en-US');

export const dictionaries: Record<Lang, Dictionary> = {
  en: {
    appTitle: 'Movie Mining',
    tagline: 'Item-to-item movie recommendations from the project data',
    switchLabel: 'العربية',
    userSectionTitle: 'Choose a user',
    userLabel: 'User id',
    userPlaceholder: 'For example 1',
    show: 'Show recommendations',
    loading: 'Loading...',
    invalidId: 'Type a whole number, for example 1.',
    sampleUsers: 'Sample users',
    ratedMovies: (count) => `${format(count)} movies rated`,
    likedMovies: (count) => `${format(count)} of them rated 4 or 5`,
    recommendationsTitle: (userId) => `Recommendations for user ${format(userId)}`,
    emptyRecommendations: 'This user has no recommendations in the data.',
    score: 'score',
    because: (title) => `Because you liked ${title}`,
    similarTitle: (title) => `Similar to ${title}`,
    similarSubtitle: 'Nearest neighbours by rating pattern',
    close: 'Close',
    viewSimilar: 'Show similar movies',
    movieFallback: (movieId) => `Movie #${format(movieId)}`,
    errorTitle: 'Something went wrong',
    tryAgain: 'Try again',
    healthLine: (users, movies, ratings) =>
      `API is up · ${format(users)} users · ${format(movies)} movies · ${format(ratings)} ratings`,
    apiUnreachable:
      'Cannot reach the API. Start it with java -jar api/target/movie-mining-api.jar, then reload this page.',
    hint: 'Click any movie to see the movies most similar to it.',
  },
  ar: {
    appTitle: 'تعدين الأفلام',
    tagline: 'توصيات فيلم لفيلم من بيانات المشروع',
    switchLabel: 'English',
    userSectionTitle: 'اختر مستخدمًا',
    userLabel: 'رقم المستخدم',
    userPlaceholder: 'مثال: 1',
    show: 'اعرض التوصيات',
    loading: 'جارٍ التحميل...',
    invalidId: 'اكتب رقمًا صحيحًا، مثال: 1',
    sampleUsers: 'مستخدمون للتجربة',
    ratedMovies: (count) => `قيّم ${format(count)} فيلمًا`,
    likedMovies: (count) => `${format(count)} منها بتقييم 4 أو 5`,
    recommendationsTitle: (userId) => `توصيات للمستخدم ${format(userId)}`,
    emptyRecommendations: 'لا توجد توصيات لهذا المستخدم في البيانات.',
    score: 'الدرجة',
    because: (title) => `لأنك أحببت ${title}`,
    similarTitle: (title) => `مشابه لـ ${title}`,
    similarSubtitle: 'أقرب الأفلام في نمط التقييمات',
    close: 'إغلاق',
    viewSimilar: 'اعرض الأفلام المشابهة',
    movieFallback: (movieId) => `فيلم #${format(movieId)}`,
    errorTitle: 'حدث خطأ',
    tryAgain: 'حاول مرة أخرى',
    healthLine: (users, movies, ratings) =>
      `الـAPI يعمل · ${format(users)} مستخدمًا · ${format(movies)} فيلمًا · ${format(ratings)} تقييمًا`,
    apiUnreachable:
      'لا يمكن الوصول إلى الـAPI. شغّله بالأمر java -jar api/target/movie-mining-api.jar ثم أعد تحميل الصفحة.',
    hint: 'اضغط على أي فيلم لعرض الأفلام الأقرب إليه.',
  },
};
